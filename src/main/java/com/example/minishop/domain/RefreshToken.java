package com.example.minishop.domain;

// [STEP 3-6-2 | 추가]

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ManyToOne:
    // 여러 Refresh Token이 한 명의 회원에게 속할 수 있다.
    //
    // FetchType.LAZY:
    // 회원 정보가 실제로 필요할 때 조회한다.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)

    // JoinColumn:
    // Member와 연결할 DB의 외래키 컬럼 지정
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // 토큰 원문 대신 SHA-256 해시 값 저장
    @Column(name = "token_hash",
            nullable = false,
            unique = true,
            length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected RefreshToken() {
    }

    public RefreshToken(
            Member member,
            String tokenHash,
            LocalDateTime expiresAt,
            LocalDateTime createdAt) {

        this.member = member;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    // rotate():
    // 기존 Refresh Token 해시를 새로운 해시로 교체
    //
    // Dirty Checking을 이용해 UPDATE SQL 실행
    // 최초 발급한 만료 시간은 연장하지 않는다.
    public void rotate(String newTokenHash) {

        this.tokenHash = newTokenHash;
    }

    // isAfter():
    // 특정 시간이 다른 시간보다 이후인지 확인
    //
    // 만료 시간이 현재 시간보다 이후이면 아직 유효하다.
    public boolean isExpired(LocalDateTime now) {

        return !expiresAt.isAfter(now);
    }

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}