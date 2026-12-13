package com.example.minishop.dto;

// [STEP 3-2-2 | 추가]

import com.example.minishop.domain.Member;
import com.example.minishop.domain.MemberRole;

import java.time.LocalDateTime;

// 회원 정보를 사용자에게 반환하기 위한 응답 DTO
// 보안을 위해 비밀번호 및 비밀번호 해시는 포함하지 않는다.
public record MemberResponse(

        Long id,
        String email,
        String name,
        MemberRole role,
        LocalDateTime createdAt

) {

    // Member Entity를 응답 DTO로 변환하는 메서드
    public static MemberResponse from(Member member) {

        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getName(),
                member.getRole(),
                member.getCreatedAt()
        );
    }
}