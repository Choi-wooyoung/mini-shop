package com.example.minishop.dto;

// [STEP 2-15-2 | 추가]

import java.time.LocalDate;

// LocalDate: 시간 없이 연도, 월, 일만 관리하는 Java 클래스
// LocalDateTime과 달리 시, 분, 초가 포함되지 않는다.

// 일별 매출 조회 결과를 전달하기 위한 DTO
public record DailySalesResponse(

        // 매출 발생 날짜
        LocalDate salesDate,

        // 해당 날짜의 총매출
        long totalSales,

        // 해당 날짜의 정상 주문 건수
        long orderCount

) {
}