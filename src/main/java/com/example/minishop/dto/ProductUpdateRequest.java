
package com.example.minishop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        @PositiveOrZero
        Integer price,

        @NotNull
        @PositiveOrZero
        Integer stockQuantity,

        @Size(max = 500)
        String description,

        // [STEP 2-10-7 | 추가]
        // 사용자가 상품을 조회했을 당시의 버전
        // 기존 상품이 변경되었는지 확인하기 위해 사용
        @NotNull
        @PositiveOrZero
        Long version

) {
}
