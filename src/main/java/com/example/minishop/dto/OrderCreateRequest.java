
package com.example.minishop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

// 주문 등록 요청 DTO
public record OrderCreateRequest(

        // NotEmpty: null 또는 비어 있는 목록 금지
        // Size: 한 번에 전달할 주문 상세 개수 제한
        // Valid: 리스트 내부의 DTO까지 유효성 검사
        @NotEmpty
        @Size(max = 100)
        List<@NotNull @Valid OrderItemRequest> items

) {

    // 중첩 record: OrderCreateRequest 내부에
    // 주문 상세 데이터를 전달할 자료형을 정의
    public record OrderItemRequest(

            // 주문할 상품의 고유 번호
            @NotNull
            @Positive
            Long productId,

            // 주문 수량은 1 이상이어야 한다.
            @NotNull
            @Positive
            @Max(10000)
            Integer quantity

    ) {
    }
}
