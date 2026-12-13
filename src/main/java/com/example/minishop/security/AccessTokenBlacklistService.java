package com.example.minishop.security;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;

import java.time.Duration;
import java.time.Instant;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

// [STEP 4-3 | 추가]
// 로그아웃한 Access Token을 Redis에서 관리하는 클래스
@Service
public class AccessTokenBlacklistService {

    // Redis에 저장할 Key의 공통 이름
    private static final String KEY_PREFIX = "mini-shop:blacklist:";

    // JWT 만료 시간 검증 시 허용되는 시간 오차 60초
    private static final long CLOCK_SKEW_SECONDS = 60;

    // StringRedisTemplate:
    // Redis에 문자열 형태의 Key와 Value를
    // 저장하고 조회할 수 있도록 제공되는 객체
    private final StringRedisTemplate redisTemplate;

    public AccessTokenBlacklistService(
            StringRedisTemplate redisTemplate) {

        this.redisTemplate = redisTemplate;
    }

    // 로그아웃한 Access Token을 Blacklist에 등록
    public void blacklist(Jwt jwt) {

        // 기존 토큰의 만료 시간
        Instant expiresAt = jwt.getExpiresAt();

        if (expiresAt == null) {
            return;
        }

        // Duration.between():
        // 두 시간 사이의 차이를 계산
        // JWT 검증의 시간 오차까지 고려하여 TTL 설정
        Duration ttl = Duration.between(
                Instant.now(),
                expiresAt.plusSeconds(CLOCK_SKEW_SECONDS + 1)
        );

        // 이미 완전히 만료된 토큰은 저장하지 않음
        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }

        // 실제 토큰 대신 해시값을 Key로 사용
        String key = KEY_PREFIX + hash(jwt.getTokenValue());

        // opsForValue():
        // Redis의 문자열 데이터를 다루는 기능

        // set(key, value, ttl):
        // Key와 Value를 저장하면서 유효기간까지 설정
        redisTemplate.opsForValue().set(key, "1", ttl);
    }

    // 해당 Access Token이 Blacklist에 등록되어 있는지 확인
    public boolean isBlacklisted(Jwt jwt) {

        String key = KEY_PREFIX + hash(jwt.getTokenValue());

        // hasKey():
        // Redis에 해당 Key가 존재하는지 확인
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    // Spring Security의 JWT 검증 과정에서 호출될 메서드
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        if (isBlacklisted(jwt)) {

            // 검증 실패: 로그아웃한 토큰은 사용할 수 없음
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Access token has been revoked.",
                            null
                    )
            );
        }

        // 검증 성공
        return OAuth2TokenValidatorResult.success();
    }

    // SHA-256을 이용해 토큰을 해시값으로 변환
    private String hash(String token) {

        try {

            // MessageDigest:
            // 데이터를 일정한 길이의 해시값으로 변환하는 클래스
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            // 문자열을 바이트 배열로 변환한 후 해시 처리
            byte[] hashedBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            // HexFormat:
            // 바이트 배열을 16진수 문자열로 변환
            return HexFormat.of().formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 is not available.",
                    e
            );
        }
    }
}