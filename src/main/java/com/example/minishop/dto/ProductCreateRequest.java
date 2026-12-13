
package com.example.minishop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// 상품 등록에 필요한 데이터를 전달받는 DTO
// record: 데이터를 담는 객체를 간결하게 작성하는 Java 문법
// 생성자와 데이터 조회 메서드 등을 자동으로 제공한다.
public record ProductCreateRequest(

        // NotBlank: null, 빈 문자열, 공백만 있는 문자열 금지
        // Size: 문자열의 최대 길이 제한
        @NotBlank
        @Size(max = 100)
        String name,

        // Integer: int와 달리 null을 가질 수 있다.
        // NotNull: 가격 입력 누락 방지
        // PositiveOrZero: 0 이상의 숫자만 허용
        @NotNull
        @PositiveOrZero
        Integer price,

        // 재고 수량 입력 누락 및 음수 방지
        @NotNull
        @PositiveOrZero
        Integer stockQuantity,

        // 상품 설명은 생략할 수 있지만 최대 500자로 제한
        @Size(max = 500)
        String description

) {
}
