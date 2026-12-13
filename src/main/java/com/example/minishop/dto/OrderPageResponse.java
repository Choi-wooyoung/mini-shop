package com.example.minishop.dto;

// [STEP 2-13-1 | 추가]

import java.util.List;

// Page: Spring Data JPA의 페이지 조회 결과 객체
import org.springframework.data.domain.Page;

// 페이지 조회 결과를 클라이언트에 전달하기 위한 DTO
// 주문 데이터뿐만 아니라 전체 페이지 정보도 전달한다.
public record OrderPageResponse(

        // 현재 페이지에 포함된 주문 목록
        List<OrderResponse> content,

        // 현재 페이지 번호 (0부터 시작)
        int page,

        // 페이지당 최대 주문 개수
        int size,

        // 전체 주문 개수
        long totalElements,

        // 전체 페이지 개수
        int totalPages,

        // 다음 페이지가 존재하는지 여부
        boolean hasNext,

        // 이전 페이지가 존재하는지 여부
        boolean hasPrevious

) {

    // from():
    // Spring Data JPA의 Page 객체를
    // 우리가 정의한 응답 DTO로 변환한다.
    public static OrderPageResponse from(
            Page<OrderResponse> result) {

        return new OrderPageResponse(

                // getContent(): 현재 페이지의 데이터 목록
                result.getContent(),

                // getNumber(): 현재 페이지 번호
                result.getNumber(),

                // getSize(): 페이지당 최대 데이터 개수
                result.getSize(),

                // getTotalElements(): 전체 데이터 개수
                result.getTotalElements(),

                // getTotalPages(): 전체 페이지 개수
                result.getTotalPages(),

                // hasNext(): 다음 페이지 존재 여부
                result.hasNext(),

                // hasPrevious(): 이전 페이지 존재 여부
                result.hasPrevious()
        );
    }
}