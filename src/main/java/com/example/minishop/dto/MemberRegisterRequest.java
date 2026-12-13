package com.example.minishop.dto;

// [STEP 3-2-2 | 추가]

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 회원가입 요청 데이터를 전달받는 DTO
public record MemberRegisterRequest(

        // @NotBlank:
        // null, 빈 문자열, 공백만 있는 문자열을 허용하지 않는다.

        // @Email:
        // 이메일 형식에 맞는지 검사한다.

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        // 비밀번호는 최소 15자 이상으로 설정
        // BCrypt의 실제 72바이트 제한은 Service에서 추가 검증
        @NotBlank
        @Size(min = 15, max = 72)
        String password,

        // 회원 이름은 최대 50자
        @NotBlank
        @Size(max = 50)
        String name

) {
}