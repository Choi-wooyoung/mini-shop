package com.example.minishop.config;

// [STEP 3-3-2 | 추가]

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

// [STEP 3-5-3 | 추가]

// JWT의 Claim을 Spring Security 권한으로 변환
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

// JWT를 Spring Security 인증 객체로 변환
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

// 토큰 인증 실패 시 401 응답 처리
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;

// 인증된 사용자의 권한 부족 시 403 응답 처리
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
// [STEP 3-10-2 | 추가]
import com.example.minishop.security.SecurityErrorHandler;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // [STEP 3-5-3 | 추가]
    // JWT 내부의 role 정보를 Spring Security 권한으로 변환

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        // setAuthoritiesClaimName():
        // JWT의 어떤 Claim을 권한 정보로 사용할지 지정

        authoritiesConverter.setAuthoritiesClaimName("role");

        // setAuthorityPrefix():
        // 권한 이름 앞에 붙일 문자열 지정
        // USER → ROLE_USER
        // ADMIN → ROLE_ADMIN

        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        // JWT의 권한을 변환하는 기능을 연결한다.

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    // [STEP 3-5-3 | 수정]

    // [STEP 3-10-2 | 수정]
// Spring이 관리하는 SecurityErrorHandler 객체를 전달받는다.

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter authenticationConverter,
            SecurityErrorHandler securityErrorHandler
    ) throws Exception {

        http

                // [STEP 3-3-2 | 추가]
                // 기존 보안 설정 유지

                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // [STEP 3-5-3 | 수정]
                // Bearer Token 인증 관련 오류 처리

                // [STEP 3-10-2 | 수정]
// Spring Security의 인증 및 권한 오류 처리기 연결

                .exceptionHandling(exception -> exception

                        // 인증 실패 처리
                        .authenticationEntryPoint(securityErrorHandler)

                        // 권한 부족 처리
                        .accessDeniedHandler(securityErrorHandler)
                )

                // [STEP 3-5-3 | 추가]
                // JWT 검증 기능을 Spring Security에 연결

                // oauth2ResourceServer():
                // Bearer Token을 이용한 인증 기능을 활성화
                //
                // Spring에 등록된 JwtDecoder를 이용해
                // 토큰의 서명 및 Claim을 검증한다.
                //
                // 검증에 성공하면 인증 객체를 생성하고
                // SecurityContext에 인증 정보를 저장한다.

                // [STEP 3-10-2 | 수정]
                // JWT 인증 기능과 오류 처리기 연결

                .oauth2ResourceServer(oauth2 -> oauth2

                        // JWT 검증 실패 시 사용할 처리기
                        .authenticationEntryPoint(securityErrorHandler)

                        // 접근 권한 부족 시 사용할 처리기
                        .accessDeniedHandler(securityErrorHandler)

                        // 기존 JWT 권한 변환 기능 유지
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        authenticationConverter
                                )
                        )
                )

                // 기존 접근 권한 설정

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                                // [STEP 3-6-5 | 수정]
// Access Token이 없는 경우에도
// 회원가입, 로그인, 토큰 재발급, 로그아웃 가능

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/auth/register",
                                        "/api/auth/login",
                                        "/api/auth/refresh",
                                        "/api/auth/logout"
                                ).permitAll()

                        // [STEP 3-5-3 | 추가]
                        // 내 정보 조회는 로그인한 회원만 허용

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/me"
                        ).authenticated()

                        // 상품 조회는 누구나 가능

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/*"
                        ).permitAll()

                        // 상품 등록, 수정, 삭제는 관리자만 가능

                        .requestMatchers(
                                "/api/products",
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        // 매출 통계는 관리자만 가능

                        .requestMatchers(
                                "/api/sales/**"
                        ).hasRole("ADMIN")

                        // [STEP 3-5-3 | 수정]
                        // 주문과 회원의 소유권을 연결하기 전까지
                        // 주문 기능은 임시로 차단한다.

                                // [STEP 3-8-11 | 수정]
                                // 인증된 일반 회원 및 관리자에게 주문 API 접근 허용
                                // 실제 주문 소유권은 OrderService와 Repository에서 검사

                                .requestMatchers(
                                        "/api/orders",
                                        "/api/orders/**"
                                ).hasAnyRole("USER", "ADMIN")

                        // 지정하지 않은 나머지 요청은 차단

                        .anyRequest().denyAll()
                );

        return http.build();
    }
}