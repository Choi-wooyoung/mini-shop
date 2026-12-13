package com.example.minishop.config;

// [STEP 3-4-2 | 추가]

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.util.Base64;

// [STEP 4-3 | 추가]
import com.example.minishop.security.AccessTokenBlacklistService;

// [STEP 3-5-2 | 추가]

// Jwt: 검증 및 해석된 JWT 정보를 담는 객체
import org.springframework.security.oauth2.jwt.Jwt;

// JwtDecoder: JWT를 해석하고 검증하는 인터페이스
import org.springframework.security.oauth2.jwt.JwtDecoder;

// NimbusJwtDecoder: JwtDecoder의 실제 구현 클래스
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

// JwtValidators: 기본적인 JWT 검증 기능 제공
import org.springframework.security.oauth2.jwt.JwtValidators;

// JwtClaimValidator: 특정 Claim의 값을 검사
import org.springframework.security.oauth2.jwt.JwtClaimValidator;

// OAuth2TokenValidator: 토큰 검증 규칙을 정의하는 인터페이스
import org.springframework.security.oauth2.core.OAuth2TokenValidator;

// DelegatingOAuth2TokenValidator:
// 여러 토큰 검증 규칙을 하나로 묶어 실행
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;

import java.time.Instant;
import java.util.List;

@Configuration
public class JwtConfig {

    // [STEP 3-4-2 | 추가]
    // JWT 서명 및 검증에 사용할 비밀키

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${app.jwt.secret}") String secret) {

        byte[] keyBytes =
                Base64.getDecoder().decode(secret);

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT secret must be at least 32 bytes."
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    // [STEP 3-4-2 | 추가]
    // JWT 발급 기능

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {

        return NimbusJwtEncoder
                .withSecretKey(jwtSecretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    // [STEP 3-5-2 | 추가]
    // JWT 검증 기능

    // [STEP 4-3 | 수정]
    // JWT 검증 과정에서 Blacklist 확인을 하기 위해
    // AccessTokenBlacklistService 객체를 주입받음
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            AccessTokenBlacklistService blacklistService) {

        // withSecretKey():
        // JWT 발급에 사용했던 동일한 비밀키를 사용한다.

        // macAlgorithm():
        // 허용할 서명 알고리즘을 HS256으로 제한한다.

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // 1. 기본 검증 및 발급자 검증
        // 만료 시간, 토큰 사용 가능 시간 등을 검사하고
        // 발급자(iss)가 mini-shop인지 확인한다.

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(
                        "mini-shop"
                );

        // 2. Audience 검증
        // 우리 서비스에서 사용할 목적으로
        // 발급된 토큰인지 확인한다.

        OAuth2TokenValidator<Jwt> audienceValidator =
                new JwtClaimValidator<List<String>>(
                        "aud",
                        audience -> audience != null
                                && audience.contains("mini-shop-api")
                );

        // 3. 토큰 종류 검증
        // Access Token만 API 인증에 사용하도록 제한한다.
        // 이후 Refresh Token이 추가될 때도 구분할 수 있다.

        OAuth2TokenValidator<Jwt> tokenTypeValidator =
                new JwtClaimValidator<String>(
                        "tokenType",
                        "access"::equals
                );

        // 4. 만료 시간 존재 여부 검증
        // 만료 시간 자체가 없는 토큰은 허용하지 않는다.

        OAuth2TokenValidator<Jwt> expirationValidator =
                new JwtClaimValidator<Instant>(
                        "exp",
                        expiration -> expiration != null
                );

        // 5. 회원 번호 검증
        // sub에는 올바른 회원 번호가 들어 있어야 한다.

        OAuth2TokenValidator<Jwt> subjectValidator =
                new JwtClaimValidator<String>(
                        "sub",
                        this::isValidMemberId
                );

        // 6. 회원 권한 검증
        // USER 또는 ADMIN만 허용한다.

        OAuth2TokenValidator<Jwt> roleValidator =
                new JwtClaimValidator<String>(
                        "role",
                        role -> "USER".equals(role)
                                || "ADMIN".equals(role)
                );

        // 7. 모든 검증 규칙을 하나로 연결

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator,
                        tokenTypeValidator,
                        expirationValidator,
                        subjectValidator,
                        roleValidator,
                        // [STEP 4-3 | 추가]
                        // Redis Blacklist에 등록된 토큰인지 검사
                        blacklistService::validate
                )

        );

        return decoder;
    }

    // [STEP 3-5-2 | 추가]
    // 회원 번호가 정상적인 양의 정수인지 확인

    private boolean isValidMemberId(String subject) {

        if (subject == null) {
            return false;
        }

        try {

            // Long.parseLong():
            // 숫자 형태의 문자열을 long 자료형으로 변환

            return Long.parseLong(subject) > 0;

        } catch (NumberFormatException e) {

            // 숫자로 변환할 수 없는 문자열이면 검증 실패

            return false;
        }
    }
}