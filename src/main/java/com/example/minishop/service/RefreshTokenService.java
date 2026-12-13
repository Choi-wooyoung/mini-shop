package com.example.minishop.service;

// [STEP 3-6-3 | 추가]

import com.example.minishop.domain.Member;
import com.example.minishop.domain.RefreshToken;

import com.example.minishop.dto.LoginResponse;
import com.example.minishop.repository.RefreshTokenRepository;
import com.example.minishop.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// SecureRandom:
// 보안 목적으로 사용할 수 있는 예측하기 어려운 난수 생성기
import java.security.SecureRandom;

// MessageDigest:
// SHA-256 등 해시 알고리즘을 사용할 수 있는 Java 클래스
import java.security.MessageDigest;

import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

import java.util.Base64;

// HexFormat:
// 바이트 배열을 16진수 문자열로 변환하는 클래스
import java.util.HexFormat;

import java.time.LocalDateTime;

// ZoneOffset:
// 시간대와 UTC의 차이를 표현하는 클래스
import java.time.ZoneOffset;

@Service
public class RefreshTokenService {

    // Refresh Token 유효기간: 7일
    private static final long REFRESH_TOKEN_DAYS = 7;

    private final SecureRandom secureRandom =
            new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;

    private final JwtService jwtService;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    // ==========================================
    // 1. 로그인 시 최초 토큰 발급
    // ==========================================

    @Transactional
    public LoginResponse issue(Member member) {

        // 1. Refresh Token 원문 생성
        String rawToken = generateToken();

        // 2. DB에 저장할 해시 값 생성
        String tokenHash = hashToken(rawToken);

        // 3. 현재 시간을 UTC 기준으로 가져오기
        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        // 4. 만료 시간은 최초 발급 시점부터 7일
        LocalDateTime expiresAt =
                now.plusDays(REFRESH_TOKEN_DAYS);

        // 5. Refresh Token Entity 생성
        RefreshToken refreshToken = new RefreshToken(
                member,
                tokenHash,
                expiresAt,
                now
        );

        // 6. DB에 토큰 해시 저장
        refreshTokenRepository.save(refreshToken);

        // 7. Access Token과 Refresh Token 반환
        return createResponse(
                member,
                rawToken,
                expiresAt
        );
    }

    // ==========================================
    // 2. Refresh Token을 이용한 토큰 재발급
    // ==========================================

    @Transactional
    public LoginResponse refresh(String rawToken) {

        // 1. 사용자가 보낸 토큰을 해싱
        String tokenHash = hashToken(rawToken);

        // 2. DB에서 동일한 해시 값을 가진 토큰 조회
        // 비관적 락을 이용해 동시에 수정하지 못하도록 한다.

        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByTokenHashForUpdate(tokenHash)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid refresh token."
                                )
                        );

        // 3. 만료 시간 확인
        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        if (refreshToken.isExpired(now)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token expired."
            );
        }

        // 4. 해당 토큰을 발급받았던 회원 조회
        Member member = refreshToken.getMember();

        // 5. 새로운 Refresh Token 생성
        String newRawToken = generateToken();

        // 6. 새로운 토큰의 해시 값 생성
        String newTokenHash = hashToken(newRawToken);

        // 7. 기존 토큰 해시를 새로운 해시로 교체
        // Dirty Checking에 의해 UPDATE SQL이 실행된다.
        //
        // 기존 토큰으로는 다시 조회할 수 없게 된다.
        refreshToken.rotate(newTokenHash);

        // 8. 새로운 Access Token과 Refresh Token 반환
        // 최초 발급 시 설정한 만료 시간은 유지한다.
        return createResponse(
                member,
                newRawToken,
                refreshToken.getExpiresAt()
        );
    }

    // ==========================================
    // 3. 로그아웃
    // ==========================================

    @Transactional
    public void logout(String rawToken) {

        // 1. 사용자에게 전달받은 토큰 해싱
        String tokenHash = hashToken(rawToken);

        // 2. DB에서 토큰을 찾아 삭제
        //
        // ifPresent():
        // Optional 안에 객체가 존재할 경우에만 실행
        //
        // 이미 삭제된 토큰이라면 아무 작업도 하지 않는다.

        refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .ifPresent(refreshTokenRepository::delete);
    }

    // ==========================================
    // 4. Refresh Token 원문 생성
    // ==========================================

    private String generateToken() {

        // 32바이트 크기의 배열 생성
        byte[] bytes = new byte[32];

        // nextBytes():
        // 배열을 보안용 무작위 데이터로 채운다.
        secureRandom.nextBytes(bytes);

        // getUrlEncoder():
        // URL에 사용하기 적합한 Base64 인코딩 방식
        //
        // withoutPadding():
        // 문자열 끝의 = 문자를 제거
        //
        // encodeToString():
        // 바이트 배열을 문자열로 변환
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // ==========================================
    // 5. SHA-256 해시 값 생성
    // ==========================================

    private String hashToken(String rawToken) {

        try {

            // getInstance():
            // 지정한 해시 알고리즘을 사용할 객체 생성
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            // digest():
            // 입력한 바이트 배열의 해시 값을 계산
            byte[] hashedBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            // formatHex():
            // 32바이트 해시를 64자리 16진수 문자열로 변환
            return HexFormat.of()
                    .formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException e) {

            // Java에서 SHA-256을 사용할 수 없는 경우
            // 서버 내부 설정 문제이므로 예외 발생
            throw new IllegalStateException(
                    "SHA-256 is unavailable.",
                    e
            );
        }
    }

    // ==========================================
    // 6. 공통 응답 생성
    // ==========================================

    private LoginResponse createResponse(
            Member member,
            String rawToken,
            LocalDateTime expiresAt) {

        // 기존 JwtService를 이용해 Access Token 발급
        String accessToken =
                jwtService.createAccessToken(member);

        // toInstant():
        // UTC 기준 LocalDateTime을 특정 시점으로 변환
        return new LoginResponse(
                accessToken,
                "Bearer",
                JwtService.ACCESS_TOKEN_SECONDS,
                rawToken,
                expiresAt.toInstant(ZoneOffset.UTC)
        );
    }
}