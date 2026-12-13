package com.example.minishop.dto;

import com.example.minishop.domain.Product;

// [STEP 4-2 | 추가]
// 상품 조회 결과를 전달하기 위한 응답 DTO
// Redis에 저장할 상품 데이터의 구조로도 사용한다.

public record ProductResponse(

        Long id,
        String name,
        int price,
        int stockQuantity,
        String description,
        Long version

) {

    // from():
    // Product Entity를 ProductResponse DTO로 변환한다.

    // static:
    // ProductResponse 객체를 미리 생성하지 않아도
    // 클래스 이름으로 메서드를 호출할 수 있다.

    public static ProductResponse from(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getDescription(),
                product.getVersion()
        );
    }
}