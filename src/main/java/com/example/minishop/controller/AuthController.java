package com.example.minishop.controller;

// [STEP 3-2-2 | 추가]

import com.example.minishop.dto.MemberRegisterRequest;
import com.example.minishop.dto.MemberResponse;
import com.example.minishop.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// [STEP 3-4-2 | 추가]

import com.example.minishop.dto.LoginRequest;
import com.example.minishop.dto.LoginResponse;

// [STEP 3-5-4 | 추가]

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

// [STEP 3-6-5 | 추가]

import com.example.minishop.dto.RefreshTokenRequest;
import com.example.minishop.service.RefreshTokenService;

// CacheControl:
// HTTP 응답의 캐시 저장 방식을 설정하는 클래스
import org.springframework.http.CacheControl;

// [STEP 4-3 | 추가]
import com.example.minishop.security.AccessTokenBlacklistService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // [STEP 3-6-5 | 추가]
    private final RefreshTokenService refreshTokenService;

    // [STEP 4-3 | 추가]
    private final AccessTokenBlacklistService blacklistService;

    // [STEP 3-6-5 | 수정]
    // [STEP 4-3 | 수정]
    public AuthController(
            AuthService authService,
            RefreshTokenService refreshTokenService,
            AccessTokenBlacklistService blacklistService) {

        this.authService = authService;
        this.refreshTokenService = refreshTokenService;

        // Blacklist 기능을 사용하기 위해 객체 주입
        this.blacklistService = blacklistService;
    }

    // [STEP 3-2-2 | 추가]
    @PostMapping("/register")
    public ResponseEntity<MemberResponse> register(
            @Valid @RequestBody MemberRegisterRequest request) {

        MemberResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // [STEP 3-4-2 | 추가]
    // [STEP 3-6-5 | 수정]

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response =
                authService.login(request);

        // noStore():
        // 토큰이 포함된 응답을 HTTP 캐시에 저장하지 않도록 한다.
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    // [STEP 3-5-4 | 추가]
    @GetMapping("/me")
    public ResponseEntity<MemberResponse> getMyInfo(
            @AuthenticationPrincipal Jwt jwt) {

        Long memberId =
                Long.valueOf(jwt.getSubject());

        MemberResponse response =
                authService.getMyInfo(memberId);

        return ResponseEntity.ok(response);
    }

    // [STEP 3-6-5 | 추가]
    // 토큰 재발급 API
    // POST /api/auth/refresh

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        LoginResponse response =
                refreshTokenService.refresh(
                        request.refreshToken()
                );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    // [STEP 3-6-5 | 추가]
    // 로그아웃 API
    // POST /api/auth/logout

    // [STEP 4-3 | 수정]
// Refresh Token 삭제 및 Access Token 폐기

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(

            @Valid @RequestBody RefreshTokenRequest request,

            // @AuthenticationPrincipal:
            // Spring Security에서 인증한 JWT 객체를 가져옴
            @AuthenticationPrincipal Jwt jwt) {

        // 기존 기능 유지
        // MySQL에 저장된 Refresh Token 삭제
        refreshTokenService.logout(request.refreshToken());

        // [STEP 4-3 | 추가]
        // 유효한 Access Token이 함께 전달되었다면
        // Redis Blacklist에 등록
        if (jwt != null) {
            blacklistService.blacklist(jwt);
        }

        // 로그아웃 성공: 204 No Content
        return ResponseEntity.noContent().build();
    }
}