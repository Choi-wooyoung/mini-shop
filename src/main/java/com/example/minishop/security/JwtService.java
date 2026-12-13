package com.example.minishop.security;

// [STEP 3-4-2 | 추가]

import com.example.minishop.domain.Member;

import org.springframework.stereotype.Service;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;

// JwtClaimsSet: JWT Payload에 들어갈 정보들을 관리
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

// JwsHeader: JWT의 서명 알고리즘 등 Header 정보 설정
import org.springframework.security.oauth2.jwt.JwsHeader;

// JwtEncoderParameters:
// JWT를 생성하기 위해 Header와 Claims를 전달하는 객체
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

// Instant: 특정 시점의 시간을 표현하는 클래스
// JWT의 발급 및 만료 시간을 설정하기 위해 사용
import java.time.Instant;

import java.util.List;
// [STEP 4-3 | 추가]
import java.util.UUID;

@Service
public class JwtService {

    // static final: 변경하지 않는 공통 상수
    // Access Token 유효기간: 900초 = 15분
    public static final long ACCESS_TOKEN_SECONDS = 900;

    private final JwtEncoder jwtEncoder;

    // JwtConfig에서 등록한 JWT 생성 객체를 주입받는다.
    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    // [STEP 3-4-2 | 추가]
    // 로그인에 성공한 회원의 Access Token 생성

    public String createAccessToken(Member member) {

        // 현재 시간
        Instant now = Instant.now();

        // JWT Payload에 포함할 정보 설정

        JwtClaimsSet claims = JwtClaimsSet.builder()

                // issuer: 토큰을 발급한 서버
                .issuer("mini-shop")

                // subject: 토큰의 대상이 되는 사용자
                // 이메일 대신 변경되지 않는 회원 ID 사용
                .subject(member.getId().toString())

                // audience: 토큰을 사용할 서비스
                .audience(List.of("mini-shop-api"))

                // [STEP 4-3 | 추가]
                // UUID를 이용하여 토큰마다 고유한 식별자(jti) 부여
                .id(UUID.randomUUID().toString())

                // issuedAt: 토큰을 발급한 시간
                .issuedAt(now)

                // expiresAt: 토큰의 만료 시간
                // plusSeconds(): 지정한 초만큼 시간을 더함
                .expiresAt(
                        now.plusSeconds(ACCESS_TOKEN_SECONDS)
                )

                // claim(): 우리가 필요한 정보를 추가
                // name(): enum의 이름을 문자열로 반환
                .claim("role", member.getRole().name())

                // 토큰의 용도를 구분하기 위한 사용자 정의 정보
                .claim("tokenType", "access")

                .build();

        // JWT Header 설정
        // HS256 알고리즘을 사용하여 서명한다.
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        // Header와 Payload를 전달하여
        // 비밀키로 서명된 JWT를 생성한다.

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)

        // getTokenValue(): 생성된 JWT 문자열 반환
        ).getTokenValue();
    }
}