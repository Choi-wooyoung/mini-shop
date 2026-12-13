package com.example.minishop.domain;

// [STEP 4-1-4 | 추가]

// JUnit에서 테스트 메서드를 지정하는 어노테이션
import org.junit.jupiter.api.Test;

// 테스트에 표시할 이름을 지정하는 어노테이션
import org.junit.jupiter.api.DisplayName;

// 각 테스트가 시작되기 전에 실행할 메서드 지정
import org.junit.jupiter.api.BeforeEach;

// static import:
// 클래스 이름을 작성하지 않고 static 메서드를
// 직접 사용할 수 있도록 가져오는 문법

// assertThat:
// 실제 값과 예상 값을 비교하는 AssertJ 메서드
import static org.assertj.core.api.Assertions.assertThat;

// assertThatThrownBy:
// 특정 작업에서 예외가 발생하는지 검증하는 메서드
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    // 각 테스트에서 사용할 상품 객체
    private Product product;

    // @BeforeEach:
    // 각각의 @Test 메서드가 실행되기 전에 호출된다.
    // 테스트마다 새로운 상품을 생성하여
    // 이전 테스트 결과의 영향을 받지 않도록 한다.

    @BeforeEach
    void setUp() {

        product = new Product(
                "테스트 상품",
                10000,
                10,
                "JUnit 테스트용 상품"
        );
    }

    // ==========================================
    // 1. 정상 재고 차감
    // ==========================================

    // @Test:
    // JUnit이 테스트 메서드로 인식하도록 지정

    // @DisplayName:
    // 테스트 실행 결과에 표시할 이름 지정

    @Test
    @DisplayName("상품 재고를 정상적으로 차감한다")
    void decreaseStockSuccess() {

        // given: 테스트에 필요한 초기 조건
        // BeforeEach에서 재고 10개인 상품 생성

        // when: 실제 검증할 기능 실행
        product.decreaseStock(3);

        // then: 실행 결과 검증

        // assertThat(): 실제 결과 전달
        // isEqualTo(): 예상 결과와 같은지 검사

        assertThat(product.getStockQuantity())
                .isEqualTo(7);
    }

    // ==========================================
    // 2. 전체 재고 차감
    // ==========================================

    @Test
    @DisplayName("전체 재고를 주문하면 재고가 0이 된다")
    void decreaseAllStock() {

        // when
        product.decreaseStock(10);

        // then
        assertThat(product.getStockQuantity())
                .isEqualTo(0);
    }

    // ==========================================
    // 3. 재고 부족 검사
    // ==========================================

    @Test
    @DisplayName("재고보다 많은 수량을 주문하면 실패한다")
    void decreaseStockWhenInsufficient() {

        // assertThatThrownBy():
        // 람다 내부의 코드를 실행하고
        // 발생하는 예외를 검사한다.

        // () -> :
        // 매개변수 없이 실행할 작업을 전달하는 람다 표현식

        // isInstanceOf():
        // 발생한 예외가 지정한 클래스의 예외인지 검사

        assertThatThrownBy(() ->
                product.decreaseStock(11)
        ).isInstanceOf(IllegalStateException.class);

        // 실패했으므로 기존 재고가 유지되어야 한다.
        assertThat(product.getStockQuantity())
                .isEqualTo(10);
    }

    // ==========================================
    // 4. 잘못된 주문 수량 검사
    // ==========================================

    @Test
    @DisplayName("주문 수량이 0이면 실패한다")
    void decreaseStockWithInvalidQuantity() {

        assertThatThrownBy(() ->
                product.decreaseStock(0)
        ).isInstanceOf(IllegalArgumentException.class);

        assertThat(product.getStockQuantity())
                .isEqualTo(10);
    }

    // ==========================================
    // 5. 정상 재고 복구
    // ==========================================

    @Test
    @DisplayName("주문 취소 시 상품 재고를 복구한다")
    void increaseStockSuccess() {

        // when
        product.increaseStock(3);

        // then
        assertThat(product.getStockQuantity())
                .isEqualTo(13);
    }

    // ==========================================
    // 6. 잘못된 복구 수량 검사
    // ==========================================

    @Test
    @DisplayName("음수 수량으로 재고를 복구하면 실패한다")
    void increaseStockWithInvalidQuantity() {

        assertThatThrownBy(() ->
                product.increaseStock(-1)
        ).isInstanceOf(IllegalArgumentException.class);

        assertThat(product.getStockQuantity())
                .isEqualTo(10);
    }
}