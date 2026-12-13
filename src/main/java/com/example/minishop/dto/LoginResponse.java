package com.example.minishop.dto;

// [STEP 3-6-2 | 추가]
import java.time.Instant;

// [STEP 3-4-2 | 추가]
// [STEP 3-6-2 | 수정]

public record LoginResponse(

        String accessToken,

        String tokenType,

        long expiresIn,

        // [STEP 3-6-2 | 추가]
        // 재발급에 사용할 Refresh Token
        String refreshToken,

        // [STEP 3-6-2 | 추가]
        // Refresh Token이 만료되는 시점
        Instant refreshExpiresAt

) {
}