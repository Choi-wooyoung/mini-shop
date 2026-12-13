package com.example.minishop.mapper;

// [STEP 2-14-3 | 추가]
import com.example.minishop.dto.SalesSummaryResponse;
import org.apache.ibatis.annotations.Mapper;

// [STEP 2-15-2 | 추가]
import com.example.minishop.dto.DailySalesResponse;
import com.example.minishop.dto.ProductSalesResponse;

import java.time.LocalDate;
import java.util.List;

// @Param: Java 메서드의 매개변수에 이름을 지정한다.
// XML에서 해당 이름을 사용하여 전달받은 값에 접근한다.
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SalesMapper {

    // [STEP 2-14-3 | 추가]
    // 전체 총매출 및 정상 주문 건수 조회
    SalesSummaryResponse getSalesSummary();

    // [STEP 2-15-2 | 추가]
    // 일별 매출 조회
    // startDate: 조회 시작 날짜
    // endDate: 조회 종료 날짜
    // 날짜별로 여러 행이 반환될 수 있으므로 List 사용
    List<DailySalesResponse> getDailySales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // [STEP 2-15-2 | 추가]
    // 상품별 판매량 및 매출 조회
    List<ProductSalesResponse> getProductSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}