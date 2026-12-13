package com.example.minishop.repository;

// [STEP 3-6-2 | 추가]

import com.example.minishop.domain.RefreshToken;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    // PESSIMISTIC_WRITE:
    // 조회한 토큰에 비관적 락을 설정한다.
    //
    // 동시에 같은 토큰을 재발급하거나
    // 삭제하려는 요청이 들어오는 상황을 방지한다.

    @Lock(LockModeType.PESSIMISTIC_WRITE)

    // JPQL:
    // 실제 테이블이 아닌 Entity와 필드를 기준으로 조회
    @Query("""
            SELECT r
            FROM RefreshToken r
            WHERE r.tokenHash = :tokenHash
            """)

    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );
}