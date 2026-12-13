package com.example.minishop.controller;

// [STEP 2-14-3 | 추가]
import com.example.minishop.dto.SalesSummaryResponse;
import com.example.minishop.service.SalesService;

import org.springframework.web.bind.annotation.*;

// [STEP 2-15-2 | 추가]
import com.example.minishop.dto.DailySalesResponse;
import com.example.minishop.dto.ProductSalesResponse;

import java.time.LocalDate;
import java.util.List;

// DateTimeFormat:
// 문자열로 전달된 날짜를 Java 날짜 객체로
// 변환할 때 사용할 형식을 지정한다.
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private final SalesService salesService;

    // 생성자 주입
    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    // [STEP 2-14-3 | 추가]
    // 전체 총매출 및 주문 건수 조회
    @GetMapping("/summary")
    public SalesSummaryResponse getSalesSummary() {

        return salesService.getSalesSummary();
    }

    // [STEP 2-15-2 | 추가]
    // 일별 매출 조회
    @GetMapping("/daily")
    public List<DailySalesResponse> getDailySales(

            // required = false:
            // URL에 해당 파라미터가 없어도 요청 가능

            // DateTimeFormat.ISO.DATE:
            // yyyy-MM-dd 형태의 날짜 문자열을
            // LocalDate 객체로 변환한다.

            @RequestParam(
                    name = "startDate",
                    required = false
            )
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate startDate,

            @RequestParam(
                    name = "endDate",
                    required = false
            )
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate endDate) {

        return salesService.getDailySales(
                startDate, endDate
        );
    }

    // [STEP 2-15-2 | 추가]
    // 상품별 판매량 및 매출 조회
    @GetMapping("/products")
    public List<ProductSalesResponse> getProductSales(

            @RequestParam(
                    name = "startDate",
                    required = false
            )
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate startDate,

            @RequestParam(
                    name = "endDate",
                    required = false
            )
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate endDate) {

        return salesService.getProductSales(
                startDate, endDate
        );
    }
}