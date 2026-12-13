package com.example.minishop.dto;

// [STEP 2-14-3 | 추가]

// 매출 통계 조회 결과를 전달하기 위한 DTO
// totalSales: 정상 주문의 총매출
// orderCount: 정상 주문 건수

// long: int보다 큰 범위의 정수를 저장하는 자료형
// 매출 금액과 주문 건수가 증가할 수 있으므로 long 사용

public record SalesSummaryResponse(
        long totalSales,
        long orderCount
) {
}