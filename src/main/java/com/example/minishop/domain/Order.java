package com.example.minishop.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// JPQL 예약어와 충돌하지 않도록 Entity 이름 지정
@Entity(name = "ShopOrder")
@Table(name = "orders")
public class Order {

    // 주문 고유 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // [STEP 3-8-6 | 추가]
    // ManyToOne: 여러 주문이 한 명의 회원에게 연결됨
    // LAZY: 회원 정보가 필요한 시점에 조회
    // optional = false: 주문에는 회원이 반드시 존재해야 함
    @ManyToOne(fetch = FetchType.LAZY, optional = false)

    // JoinColumn: 실제 DB의 member_id 컬럼과 연결
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // 전체 주문 금액
    @Column(name = "total_amount", nullable = false)
    private long totalAmount;

    // 주문 상태를 문자열로 저장
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    // 주문 생성 시간
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 주문 취소 시간
    @Column(name = "canceled_at")
    private LocalDateTime canceledAt;

    // 하나의 주문에 여러 주문 상세가 연결됨
    // mappedBy: OrderItem의 order 필드와 연결
    // PERSIST: 신규 주문 저장 시 주문 상세도 저장
    // LAZY: 필요한 시점에 주문 상세 조회
    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.PERSIST,
            fetch = FetchType.LAZY
    )
    private List<OrderItem> items = new ArrayList<>();

    // JPA 기본 생성자
    protected Order() {
    }

    // [STEP 3-8-6 | 수정]
    // 주문을 등록한 Member 객체를 함께 전달받는다.
    public Order(Member member, LocalDateTime createdAt) {

        // 주문 소유자 지정
        this.member = member;

        this.createdAt = createdAt;
        this.status = OrderStatus.ORDERED;
        this.totalAmount = 0;
    }

    // 주문 상품 추가 및 주문 금액 계산
    public void addItem(Product product, int quantity) {

        OrderItem item = new OrderItem(
                this, product, quantity
        );

        items.add(item);

        totalAmount += item.getLineAmount();
    }

    // [STEP 2-9-8 | 추가]
    // 주문 상태 변경 및 취소 시간 기록
    public void cancel(LocalDateTime canceledAt) {

        // 이미 취소된 주문인지 확인
        if (this.status == OrderStatus.CANCELED) {
            throw new IllegalStateException(
                    "Order is already canceled."
            );
        }

        this.status = OrderStatus.CANCELED;
        this.canceledAt = canceledAt;
    }

    // Getter
    public Long getId() {
        return id;
    }

    // [STEP 3-8-6 | 추가]
    // 해당 주문을 등록한 회원 정보 반환
    public Member getMember() {
        return member;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCanceledAt() {
        return canceledAt;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }
}