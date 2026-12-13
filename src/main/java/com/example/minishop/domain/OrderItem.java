
package com.example.minishop.domain;

import jakarta.persistence.*;

// 주문 상세 정보를 관리하는 Entity
@Entity
@Table(name = "order_items")
public class OrderItem {

    // 주문 상세 고유 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ManyToOne: 여러 주문 상세가 하나의 주문에 연결됨
    // JoinColumn: 연결에 사용할 실제 외래키 컬럼 지정
    // LAZY: 연결된 주문 정보가 필요할 때 조회
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // 여러 주문 상세가 하나의 상품을 참조할 수 있다.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // 주문 당시 상품 이름
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    // 주문 수량
    @Column(nullable = false)
    private int quantity;

    // 주문 당시 상품 1개의 가격
    @Column(name = "unit_price", nullable = false)
    private int unitPrice;

    // JPA에서 사용하는 기본 생성자
    protected OrderItem() {
    }

    // 신규 주문 상세 생성자
    public OrderItem(Order order, Product product, int quantity) {

        // 어떤 주문에 속하는지 저장
        this.order = order;

        // 어떤 상품을 주문했는지 저장
        this.product = product;

        // 주문 당시 상품명과 가격을 별도로 저장
        this.productName = product.getName();
        this.unitPrice = product.getPrice();

        this.quantity = quantity;
    }

    // 개별 상품의 주문 금액 계산
    // long으로 형변환하여 int 범위를 초과하는 계산에 대비
    public long getLineAmount() {
        return (long) unitPrice * quantity;
    }

    // Getter
    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }
}
