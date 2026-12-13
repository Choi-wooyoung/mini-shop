package com.example.minishop.domain;

// [STEP 3-1-3 | 추가]

// enum(열거형):
// 사용할 수 있는 값을 미리 정해 놓는 Java 자료형
// 회원 권한을 USER 또는 ADMIN으로 제한한다.

public enum MemberRole {

    USER,   // 일반 회원

    ADMIN   // 관리자
}