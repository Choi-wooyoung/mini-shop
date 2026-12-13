package com.example.minishop.dto;

// [STEP 3-4-2 | 추가]

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 로그인할 때 사용자로부터 입력받을 데이터
public record LoginRequest(

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Size(max = 72)
        String password

) {
}