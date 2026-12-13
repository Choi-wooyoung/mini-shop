package com.example.minishop.controller;

import com.example.minishop.dto.OrderCreateRequest;
import com.example.minishop.dto.OrderResponse;
import com.example.minishop.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// [STEP 2-11-1 | 추가]
// 중복 주문 요청을 식별하기 위한 UUID
import java.util.UUID;

// [STEP 2-13-1 | 추가]
import com.example.minishop.dto.OrderPageResponse;

// [STEP 3-8-10 | 추가]
// 현재 인증된 사용자의 정보를 전달받는 어노테이션
import org.springframework.security.core.annotation.AuthenticationPrincipal;

// Spring Security가 검증한 JWT 객체
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    // 생성자 주입(DI)
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ==========================================
    // 1. 주문 등록
    // ==========================================

    // [STEP 2-11-1 | 수정]
    // [STEP 3-8-10 | 수정]

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(

            // [STEP 3-8-10 | 추가]
            // Spring Security가 검증한 JWT 전달받기
            @AuthenticationPrincipal Jwt jwt,

            // 중복 주문 방지용 요청 번호
            @RequestHeader("Idempotency-Key") UUID key,

            // 주문 요청 JSON 및 유효성 검사
            @Valid @RequestBody OrderCreateRequest request) {

        // [STEP 3-8-10 | 추가]
        // getSubject(): JWT의 sub에 저장된 회원 번호 조회
        // Long.valueOf(): 문자열을 Long 자료형으로 변환

        Long memberId = Long.valueOf(jwt.getSubject());

        // [STEP 3-8-10 | 수정]
        // 회원 번호와 멱등성 키, 주문 정보를 Service에 전달

        OrderService.CreateOrderResult result =
                orderService.createOrder(
                        memberId,
                        key.toString(),
                        request
                );

        // [STEP 2-11-1 | 추가]
        // 이미 처리된 주문이면 200 OK 반환
        if (result.replayed()) {
            return ResponseEntity.ok(result.response());
        }

        // 신규 주문의 조회 주소 생성
        URI location = URI.create(
                "/api/orders/" + result.response().id()
        );

        // 신규 주문이면 201 Created 반환
        return ResponseEntity.created(location)
                .body(result.response());
    }

    // ==========================================
    // 2. 자신의 주문 목록 조회
    // ==========================================

    // [STEP 2-13-1 | 수정]
    // [STEP 3-8-10 | 수정]

    @GetMapping
    public OrderPageResponse getOrders(

            @AuthenticationPrincipal Jwt jwt,

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "10")
            int size) {

        // JWT에서 로그인한 회원 번호 추출
        Long memberId = Long.valueOf(jwt.getSubject());

        // 자신의 주문 목록만 조회
        return orderService.getOrders(
                memberId,
                page,
                size
        );
    }

    // ==========================================
    // 3. 자신의 특정 주문 조회
    // ==========================================

    // [STEP 3-8-10 | 수정]

    @GetMapping("/{id}")
    public OrderResponse getOrderById(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("id") Long id) {

        Long memberId = Long.valueOf(jwt.getSubject());

        // 회원 번호와 주문 번호 전달
        return orderService.getOrderById(
                memberId,
                id
        );
    }

    // ==========================================
    // 4. 자신의 주문 취소
    // ==========================================

    // [STEP 2-9-8 | 추가]
    // [STEP 3-8-10 | 수정]

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("id") Long id) {

        Long memberId = Long.valueOf(jwt.getSubject());

        OrderResponse response =
                orderService.cancelOrder(
                        memberId,
                        id
                );

        return ResponseEntity.ok(response);
    }
}