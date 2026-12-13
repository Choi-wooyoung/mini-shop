package com.example.minishop.repository;

import com.example.minishop.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

// [STEP 2-10-5 | 추가]
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

// [STEP 2-13-1 | 추가]
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    // [STEP 3-8-7 | 수정]
    // 기존 전체 주문 조회를 회원별 주문 조회로 변경
    // Fetch Join과 Pagination 기능은 그대로 유지

    // o.member.id:
    // Order Entity에 연결된 Member 객체의 id를 의미
    // 실제 DB에서는 orders.member_id를 기준으로 검색

    // countQuery에도 회원 조건을 추가하여
    // 전체 페이지 개수를 자신의 주문 개수로 계산한다.

    @Query(
            value = """
                SELECT o
                FROM ShopOrder o
                LEFT JOIN FETCH o.items
                WHERE o.member.id = :memberId
                ORDER BY o.id DESC
                """,
            countQuery = """
                SELECT COUNT(o)
                FROM ShopOrder o
                WHERE o.member.id = :memberId
                """
    )
    Page<Order> findPageByMemberId(
            @Param("memberId") Long memberId,
            Pageable pageable
    );

    // [STEP 3-8-7 | 수정]
    // 주문 번호와 회원 번호가 모두 일치하는 주문 조회
    // 주문 상세도 함께 조회하여 N+1 문제 방지

    @Query("""
            SELECT o
            FROM ShopOrder o
            LEFT JOIN FETCH o.items
            WHERE o.id = :orderId
            AND o.member.id = :memberId
            """)
    Optional<Order> findByIdAndMemberIdWithItems(
            @Param("orderId") Long orderId,
            @Param("memberId") Long memberId
    );

    // [STEP 2-10-5 | 추가]
    // [STEP 3-8-7 | 수정]
    // 주문 취소를 위한 회원별 주문 조회 및 비관적 락
    // 자신의 주문일 때만 조회 결과가 반환된다.

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT o
            FROM ShopOrder o
            WHERE o.id = :orderId
            AND o.member.id = :memberId
            """)
    Optional<Order> findByIdAndMemberIdForUpdate(
            @Param("orderId") Long orderId,
            @Param("memberId") Long memberId
    );
}