package com.example.minishop.dto;

// [STEP 3-6-2 | 추가]

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// 토큰 재발급 및 로그아웃 요청 DTO
public record RefreshTokenRequest(

        @NotBlank

        // Pattern:
        // 정규표현식을 이용해 문자열 형식을 검사
        //
        // 영문 대소문자, 숫자, _, - 만 허용
        // 총 43자리인지 검사
        @Pattern(regexp = "[A-Za-z0-9_-]{43}")

        String refreshToken

) {
}