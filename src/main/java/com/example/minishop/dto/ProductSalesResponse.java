package com.example.minishop.dto;

// [STEP 2-15-2 | 추가]

// 상품별 판매량 및 매출 조회 결과 DTO
public record ProductSalesResponse(

        // 상품 고유 번호
        Long productId,

        // 상품 이름
        String productName,

        // 상품별 누적 판매 수량
        long totalQuantity,

        // 상품별 누적 판매 금액
        long totalSales

) {
}