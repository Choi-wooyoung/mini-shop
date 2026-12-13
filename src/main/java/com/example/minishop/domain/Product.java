
package com.example.minishop.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    // 상품 고유 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 상품명
    @Column(nullable = false, length = 100)
    private String name;

    // 상품 가격
    @Column(nullable = false)
    private int price;

    // 상품 재고 수량
    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    // 상품 설명
    @Column(length = 500)
    private String description;

    // [STEP 2-10-7 | 추가]
    // 낙관적 락에 사용하는 버전 정보
    // Hibernate가 버전 증가 및 충돌 검사를 관리
    @Version
    @Column(nullable = false)
    private Long version;

    // JPA 기본 생성자
    protected Product() {
    }

    // 상품 등록 생성자
    public Product(String name, int price,
                   int stockQuantity, String description) {
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.description = description;
    }

    // 상품 정보 수정
    public void update(String name, int price,
                       int stockQuantity, String description) {
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.description = description;
    }

    // 재고 차감
    public void decreaseStock(int quantity) {

        // 주문 수량 검증
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        // 재고 부족 여부 확인
        if (stockQuantity < quantity) {
            throw new IllegalStateException(
                    "Insufficient stock. Product ID: " + id
            );
        }

        this.stockQuantity -= quantity;
    }

    // [STEP 2-9-8 | 추가]
    // 주문 취소 시 상품 재고 복구
    public void increaseStock(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        // int 최대 범위 초과 방지
        if (quantity > Integer.MAX_VALUE - stockQuantity) {
            throw new IllegalStateException(
                    "Stock quantity overflow."
            );
        }

        this.stockQuantity += quantity;
    }

    // Getter
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    // [STEP 2-10-7 | 추가]
    // 현재 상품의 버전 정보 조회
    public Long getVersion() {
        return version;
    }
}
