package com.example.minishop.service;

// [STEP 2-14-3 | 추가]
import com.example.minishop.dto.SalesSummaryResponse;
import com.example.minishop.mapper.SalesMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [STEP 2-15-2 | 추가]
import com.example.minishop.dto.DailySalesResponse;
import com.example.minishop.dto.ProductSalesResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class SalesService {

    private final SalesMapper salesMapper;

    // 생성자 주입(DI)
    public SalesService(SalesMapper salesMapper) {
        this.salesMapper = salesMapper;
    }

    // [STEP 2-14-3 | 추가]
    // 전체 총매출 및 정상 주문 건수 조회
    @Transactional(readOnly = true)
    public SalesSummaryResponse getSalesSummary() {

        return salesMapper.getSalesSummary();
    }

    // [STEP 2-15-2 | 추가]
    // 일별 매출 조회
    @Transactional(readOnly = true)
    public List<DailySalesResponse> getDailySales(
            LocalDate startDate,
            LocalDate endDate) {

        // 조회 날짜가 올바른지 검증
        validateDateRange(startDate, endDate);

        // Mapper에 날짜 조건을 전달
        return salesMapper.getDailySales(
                startDate, endDate
        );
    }

    // [STEP 2-15-2 | 추가]
    // 상품별 판매량 및 매출 조회
    @Transactional(readOnly = true)
    public List<ProductSalesResponse> getProductSales(
            LocalDate startDate,
            LocalDate endDate) {

        validateDateRange(startDate, endDate);

        return salesMapper.getProductSales(
                startDate, endDate
        );
    }

    // [STEP 2-15-2 | 추가]
    // 날짜 범위를 검증하는 공통 메서드
    // 두 조회 기능에서 중복되는 검증 코드를 분리
    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        // isAfter(): 특정 날짜보다 이후인지 확인
        // 시작 날짜가 종료 날짜보다 늦으면
        // 올바르지 않은 조회 조건으로 판단한다.

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date must not be after end date."
            );
        }
    }
}