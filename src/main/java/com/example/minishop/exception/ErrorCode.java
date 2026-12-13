package com.example.minishop.exception;

import org.springframework.http.HttpStatus;

// [STEP 3-9-2 | 추가]

// enum:
// 정해진 종류의 값을 정의하기 위한 Java 자료형
// 이번에는 프로젝트에서 사용하는 오류 종류를 관리한다.

public enum ErrorCode {

    // ==========================================
    // 공통 오류
    // ==========================================

    BAD_REQUEST(
            HttpStatus.BAD_REQUEST,
            "잘못된 요청입니다."
    ),

    VALIDATION_FAILED(
            HttpStatus.BAD_REQUEST,
            "입력값이 올바르지 않습니다."
    ),

    INVALID_JSON(
            HttpStatus.BAD_REQUEST,
            "요청 JSON 형식이 올바르지 않습니다."
    ),

    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "인증이 필요하거나 인증 정보가 올바르지 않습니다."
    ),

    FORBIDDEN(
            HttpStatus.FORBIDDEN,
            "접근 권한이 없습니다."
    ),

    NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "요청한 데이터를 찾을 수 없습니다."
    ),

    CONFLICT(
            HttpStatus.CONFLICT,
            "현재 데이터 상태와 충돌하는 요청입니다."
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "서버 내부 오류가 발생했습니다."
    ),

    // ==========================================
    // 상품 관련 오류
    // ==========================================

    PRODUCT_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "상품을 찾을 수 없습니다."
    ),

    INSUFFICIENT_STOCK(
            HttpStatus.CONFLICT,
            "상품 재고가 부족합니다."
    ),

    // ==========================================
    // 주문 관련 오류
    // ==========================================

    ORDER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "주문을 찾을 수 없습니다."
    ),

    ORDER_ALREADY_CANCELED(
            HttpStatus.CONFLICT,
            "이미 취소된 주문입니다."
    ),

    IDEMPOTENCY_CONFLICT(
            HttpStatus.CONFLICT,
            "동일한 요청 키에 다른 주문 내용이 전달되었습니다."
    ),

    // ==========================================
    // 회원 관련 오류
    // ==========================================

    MEMBER_NOT_FOUND(
            HttpStatus.UNAUTHORIZED,
            "회원 정보를 찾을 수 없습니다."
    ),

    DUPLICATE_EMAIL(
            HttpStatus.CONFLICT,
            "이미 사용 중인 이메일입니다."
    ),

    INVALID_CREDENTIALS(
            HttpStatus.UNAUTHORIZED,
            "이메일 또는 비밀번호가 올바르지 않습니다."
    ),

    INVALID_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "유효하지 않은 Refresh Token입니다."
    );

    // final:
    // 오류가 정의된 이후 상태 코드와 메시지가
    // 변경되지 않도록 설정한다.
    private final HttpStatus status;
    private final String message;

    // enum 생성자:
    // 각각의 오류에 HTTP 상태 코드와 메시지를 저장한다.
    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}