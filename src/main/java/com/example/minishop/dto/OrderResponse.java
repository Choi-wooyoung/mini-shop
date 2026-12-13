
package com.example.minishop.dto;

import com.example.minishop.domain.Order;
import com.example.minishop.domain.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

// 주문 처리 결과를 클라이언트에 전달하는 응답 DTO
public record OrderResponse(

        Long id,
        long totalAmount,
        OrderStatus status,
        LocalDateTime createdAt,
        LocalDateTime canceledAt,
        List<OrderItemResponse> items

) {

    // 주문 상세 응답 DTO
    public record OrderItemResponse(
            Long productId,
            String productName,
            int quantity,
            int unitPrice,
            long lineAmount
    ) {
    }

    // from(): Order Entity를 OrderResponse DTO로 변환
    // static: OrderResponse 객체를 생성하지 않고 호출 가능
    public static OrderResponse from(Order order) {

        // stream(): 리스트의 데이터를 순차적으로 처리
        // map(): 각 OrderItem을 OrderItemResponse로 변환
        // toList(): 변환한 결과를 다시 리스트로 반환
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineAmount()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getCanceledAt(),
                items
        );
    }
}
