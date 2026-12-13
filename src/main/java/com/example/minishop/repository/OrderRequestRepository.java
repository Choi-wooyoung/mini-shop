package com.example.minishop.repository;

// [STEP 2-11-1 | 추가]

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRequestRepository {

    // JdbcTemplate:
    // 직접 SQL을 작성하여 DB에 접근하는 Spring 기능
    private final JdbcTemplate jdbcTemplate;

    // 생성자 주입(DI)
    public OrderRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 기존 요청 정보를 전달하기 위한 중첩 record
    public record OrderRequest(
            String requestPayload,
            Long orderId
    ) {
    }

    // [STEP 2-11-1 | 추가]
    // [STEP 3-8-8 | 수정]
    // 회원 번호와 멱등성 키를 함께 등록

    public void register(
            Long memberId,
            String key,
            String payload) {

        // member_id와 request_key의 조합이 기본키이므로
        // 같은 회원의 같은 키일 때만 중복 처리한다.

        // ON DUPLICATE KEY UPDATE:
        // 기본키 또는 UNIQUE 값이 중복되면 UPDATE 수행
        // request_key = request_key:
        // 기존 데이터를 변경하지 않고 유지

        jdbcTemplate.update("""
                INSERT INTO order_requests
                    (member_id, request_key, request_payload)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    request_key = request_key
                """, memberId, key, payload);
    }

    // [STEP 2-11-1 | 추가]
    // [STEP 3-8-8 | 수정]
    // 자신의 멱등성 요청 정보만 조회 및 잠금

    public OrderRequest findForUpdate(
            Long memberId,
            String key) {

        // queryForObject(): SQL 조회 결과 한 건을 객체로 변환
        // FOR UPDATE: 트랜잭션이 종료될 때까지 행 잠금

        return jdbcTemplate.queryForObject("""
                SELECT request_payload, order_id
                FROM order_requests
                WHERE member_id = ?
                AND request_key = ?
                FOR UPDATE
                """,

                // RowMapper:
                // 조회된 SQL 결과를 OrderRequest 객체로 변환
                (rs, rowNum) -> new OrderRequest(
                        rs.getString("request_payload"),

                        // NULL이면 Java에서도 null 반환
                        rs.getObject("order_id", Long.class)
                ),

                memberId, key
        );
    }

    // [STEP 2-11-1 | 추가]
    // [STEP 3-8-8 | 수정]
    // 자신의 멱등성 요청에 생성된 주문 번호 연결

    public void complete(
            Long memberId,
            String key,
            Long orderId) {

        // SQL의 ? 순서:
        // 첫 번째: 생성된 주문 번호
        // 두 번째: 회원 번호
        // 세 번째: 멱등성 키

        jdbcTemplate.update("""
                UPDATE order_requests
                SET order_id = ?
                WHERE member_id = ?
                AND request_key = ?
                """, orderId, memberId, key);
    }
}