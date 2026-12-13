package com.example.minishop.domain;

// [STEP 3-1-3 | 추가]

import jakarta.persistence.*;
import java.time.LocalDateTime;

// JdbcTypeCode: Hibernate가 DB 컬럼과 연결할
// JDBC 자료형을 명시적으로 지정하는 어노테이션
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// 회원 정보를 관리하는 Entity
@Entity
@Table(name = "members")
public class Member {

    // 회원 고유 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 로그인에 사용할 이메일
    // unique = true: 이메일 중복 방지
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    // 비밀번호 원문이 아닌 해싱된 값을 저장
    @Column(name = "password_hash",
            nullable = false,
            length = 255)
    private String passwordHash;

    // 회원 이름
    @Column(nullable = false, length = 50)
    private String name;

    // Enumerated(EnumType.STRING):
    // enum의 값을 숫자가 아닌 이름으로 저장
    // 예: USER, ADMIN
    //
    // JdbcTypeCode(SqlTypes.VARCHAR):
    // MySQL의 ENUM 타입이 아닌
    // 우리가 생성한 VARCHAR 컬럼에 매핑하도록 지정

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private MemberRole role;

    // 회원가입 시간
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // JPA가 Entity 객체를 생성할 때 사용하는 기본 생성자
    protected Member() {
    }

    // 회원가입 시 사용하는 생성자
    // passwordHash에는 해싱이 완료된 값이 전달되어야 한다.
    public Member(
            String email,
            String passwordHash,
            String name) {

        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;

        // 회원가입 시 일반 회원 권한을 자동으로 부여
        // 외부에서 관리자 권한을 지정하지 못하도록 한다.
        this.role = MemberRole.USER;

        // now(): 현재 날짜와 시간 가져오기
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    // 로그인 시 비밀번호 검증에 사용
    // API 응답에서는 반환하지 않도록 주의
    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public MemberRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}