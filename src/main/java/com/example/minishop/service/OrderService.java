package com.example.minishop.service;

import com.example.minishop.domain.Order;
import com.example.minishop.domain.Product;

// [STEP 2-9-8 | 추가]
import com.example.minishop.domain.OrderItem;

import com.example.minishop.dto.OrderCreateRequest;
import com.example.minishop.dto.OrderResponse;
import com.example.minishop.repository.OrderRepository;
import com.example.minishop.repository.ProductRepository;

// [STEP 2-11-1 | 추가]
import com.example.minishop.repository.OrderRequestRepository;
import java.util.stream.Collectors;

// [STEP 3-8-9 | 추가]
// 주문한 회원을 조회하고 Order와 연결하기 위해 사용
import com.example.minishop.domain.Member;
import com.example.minishop.repository.MemberRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

// [STEP 2-10-3 | 추가]
import java.util.Comparator;

// [STEP 2-13-1 | 추가]
import com.example.minishop.dto.OrderPageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

// [STEP 3-9-6 | 추가]
import com.example.minishop.exception.CustomException;
import com.example.minishop.exception.ErrorCode;

// [STEP 4-2 | 추가]
import org.springframework.cache.annotation.CacheEvict;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // [STEP 2-11-1 | 추가]
    private final OrderRequestRepository orderRequestRepository;

    // [STEP 3-8-9 | 추가]
    // 주문한 회원의 정보를 조회하기 위한 Repository
    private final MemberRepository memberRepository;

    // [STEP 3-8-9 | 수정]
    // 기존 생성자에 MemberRepository 의존성 주입 추가



    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            OrderRequestRepository orderRequestRepository,
            MemberRepository memberRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderRequestRepository = orderRequestRepository;
        this.memberRepository = memberRepository;
    }

    // [STEP 2-11-1 | 추가]
    // 주문 처리 결과를 전달하기 위한 중첩 record
    // replayed: 기존 주문을 다시 요청했는지 여부
    public record CreateOrderResult(
            OrderResponse response,
            boolean replayed
    ) {
    }

    // ==========================================
    // 1. 주문 등록
    // ==========================================

    // [STEP 2-10-3 | 수정]
    // [STEP 2-11-1 | 수정]
    // [STEP 3-8-9 | 수정]
    // 회원 번호를 전달받아 자신의 주문으로 등록
    // [STEP 4-2 | 추가]
    // 주문으로 상품 재고가 변경되므로 기존 캐시 삭제
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public CreateOrderResult createOrder(
            Long memberId,
            String key,
            OrderCreateRequest request) {

        // [STEP 3-8-9 | 추가]
        // JWT에서 확인한 회원 번호로 실제 회원 정보 조회
        // 존재하지 않는 회원이면 주문을 등록하지 않는다.

        Member member = memberRepository
                .findById(memberId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Member not found."
                        )
                );

        // [STEP 2-10-3 | 추가]
        // [STEP 2-11-1 | 수정]
        // 상품 ID 및 수량 기준으로 정렬
        // 상품 잠금 순서를 통일하여 Deadlock 가능성을 줄임
        // 주문 내용의 순서가 달라도 같은 요청인지 비교

        List<OrderCreateRequest.OrderItemRequest> sortedItems =
                request.items()
                        .stream()
                        .sorted(Comparator.comparing(
                                OrderCreateRequest.OrderItemRequest::productId
                        ).thenComparing(
                                OrderCreateRequest.OrderItemRequest::quantity
                        ))
                        .toList();

        // [STEP 2-11-1 | 추가]
        // 주문 내용을 비교하기 위한 문자열 생성
        // 예: 상품 1번 2개, 상품 2번 1개
        // 결과: "1:2,2:1"

        String payload = sortedItems.stream()
                .map(item ->
                        item.productId() + ":" + item.quantity()
                )
                .collect(Collectors.joining(","));

        // [STEP 3-8-9 | 수정]
        // 회원 번호와 멱등성 키를 함께 전달
        // 동일한 회원의 동일한 키만 중복 처리

        orderRequestRepository.register(
                memberId, key, payload
        );

        // [STEP 3-8-9 | 수정]
        // 자신의 기존 요청 정보 조회 및 비관적 잠금

        OrderRequestRepository.OrderRequest existing =
                orderRequestRepository.findForUpdate(
                        memberId, key
                );

        // [STEP 2-11-1 | 추가]
        // 같은 회원이 같은 키로 다른 주문 내용을 보내면 차단

        // [STEP 3-9-6 | 수정]
        // 동일한 요청 키에 다른 주문 내용이 전달된 경우

        if (!existing.requestPayload().equals(payload)) {

            throw new CustomException(
                    ErrorCode.IDEMPOTENCY_CONFLICT
            );
        }

        // [STEP 2-11-1 | 추가]
        // [STEP 3-8-9 | 수정]
        // 이미 처리된 요청이라면 기존 주문 반환

        if (existing.orderId() != null) {

            // 기존 주문을 반환할 때에도
            // 반드시 회원 번호를 함께 전달하여 소유권 검사

            OrderResponse response =
                    getOrderById(memberId, existing.orderId());

            // 기존 주문이므로 재고를 다시 차감하지 않는다.
            return new CreateOrderResult(response, true);
        }

        // [STEP 3-8-9 | 수정]
        // 주문 객체 생성 시 회원 정보도 함께 전달

        Order order = new Order(
                member,
                LocalDateTime.now()
        );

        // [STEP 2-10-3 | 수정]
        // 정렬된 순서대로 상품 조회 및 재고 차감

        for (OrderCreateRequest.OrderItemRequest item
                : sortedItems) {

            // 상품 조회 및 비관적 쓰기 잠금
            Product product = productRepository
                    .findByIdForUpdate(item.productId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Product not found. ID: "
                                            + item.productId()
                            )
                    );

            try {

                // 재고 부족 여부 확인 및 재고 차감
                product.decreaseStock(item.quantity());

            } catch (IllegalStateException e) {

                // 재고 부족 시 409 반환 및 전체 롤백
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        e.getMessage()
                );
            }

            // 주문 상세 추가 및 전체 주문 금액 계산
            order.addItem(product, item.quantity());
        }

        // [STEP 2-11-1 | 수정]
        // 실제 주문을 먼저 저장하여 주문 번호 생성
        // flush는 Commit이 아니므로 이후 실패 시 롤백 가능

        Order savedOrder =
                orderRepository.saveAndFlush(order);

        // [STEP 3-8-9 | 수정]
        // 자신의 멱등성 요청에 생성된 주문 번호 연결

        orderRequestRepository.complete(
                memberId,
                key,
                savedOrder.getId()
        );

        // 신규 주문이므로 replayed = false
        return new CreateOrderResult(
                OrderResponse.from(savedOrder),
                false
        );
    }

    // ==========================================
    // 2. 자신의 주문 목록 조회
    // ==========================================

    // [STEP 2-13-1 | 수정]
    // [STEP 3-8-9 | 수정]
    // 회원별 주문 목록 및 페이지네이션

    @Transactional(readOnly = true)
    public OrderPageResponse getOrders(
            Long memberId,
            int page,
            int size) {

        // 페이지 번호 및 데이터 개수 검증
        if (page < 0 || size < 1 || size > 100
                || (long) page * size > Integer.MAX_VALUE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size."
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        // [STEP 3-8-9 | 수정]
        // 전체 주문이 아닌 자신의 주문만 조회

        Page<Order> orders =
                orderRepository.findPageByMemberId(
                        memberId,
                        pageable
                );

        // Page.map():
        // 페이지 정보는 유지하고 Entity를 DTO로 변환
        Page<OrderResponse> responses =
                orders.map(OrderResponse::from);

        return OrderPageResponse.from(responses);
    }

    // ==========================================
    // 3. 자신의 특정 주문 조회
    // ==========================================

    // [STEP 3-8-9 | 수정]
    // 회원 번호와 주문 번호를 함께 검사

    // [STEP 3-8-9 | 수정]
    // [STEP 3-9-6 | 수정]
    // 주문 조회 실패 시 CustomException 사용

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(
            Long memberId,
            Long id) {

        Order order = orderRepository
                .findByIdAndMemberIdWithItems(
                        id,
                        memberId
                )
                .orElseThrow(() ->
                        new CustomException(
                                ErrorCode.ORDER_NOT_FOUND
                        )
                );

        return OrderResponse.from(order);
    }

    // ==========================================
    // 4. 자신의 주문 취소 및 재고 복구
    // ==========================================

    // [STEP 2-9-8 | 추가]
    // [STEP 2-10-5 | 수정]
    // [STEP 3-8-9 | 수정]
    // [STEP 4-2 | 추가]
    // 주문 취소로 상품 재고가 복구되므로 기존 캐시 삭제
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public OrderResponse cancelOrder(
            Long memberId,
            Long id) {

        // [STEP 3-8-9 | 수정]
        // 자신의 주문인지 확인하면서 비관적 잠금 획득
        // 다른 회원의 주문이라면 404 반환
        // 아래의 주문 취소 및 재고 복구 로직은 실행되지 않음

        // [STEP 3-9-6 | 수정]
// 주문 취소 시 소유권 검증 실패 오류 통일

        Order order = orderRepository
                .findByIdAndMemberIdForUpdate(
                        id,
                        memberId
                )
                .orElseThrow(() ->
                        new CustomException(
                                ErrorCode.ORDER_NOT_FOUND
                        )
                );


        try {

            // 기존 주문 상태 변경 및 중복 취소 검사
            order.cancel(LocalDateTime.now());

            // [STEP 2-10-5 | 추가]
            // 상품 ID 기준으로 정렬하여 잠금 순서 통일

            List<OrderItem> sortedItems = order.getItems()
                    .stream()
                    .sorted(Comparator.comparing(
                            item -> item.getProduct().getId()
                    ))
                    .toList();

            for (OrderItem item : sortedItems) {

                Long productId = item.getProduct().getId();

                // 상품 조회 및 비관적 잠금
                Product product = productRepository
                        .findByIdForUpdate(productId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Product not found. ID: "
                                                + productId
                                )
                        );

                // 주문했던 수량만큼 재고 복구
                product.increaseStock(item.getQuantity());
            }

        } catch (IllegalStateException e) {

            // 중복 취소 또는 재고 복구 실패 시 롤백
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }

        return OrderResponse.from(order);
    }
}