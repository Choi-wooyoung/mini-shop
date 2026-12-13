package com.example.minishop.exception;

// [STEP 3-9-3 | 추가]

// extends RuntimeException:
// Java의 RuntimeException을 상속받는다.
// 기존 Java 예외 기능을 사용하면서
// 프로젝트에 필요한 오류 정보를 추가할 수 있다.

public class CustomException extends RuntimeException {

    // 발생한 오류의 종류를 저장
    private final ErrorCode errorCode;

    public CustomException(ErrorCode errorCode) {

        // super():
        // 부모 클래스인 RuntimeException의 생성자를 호출한다.
        // 부모 클래스에도 오류 메시지를 전달한다.
        super(errorCode.getMessage());

        // 프로젝트에서 정의한 오류 정보 저장
        this.errorCode = errorCode;
    }

    // 실제 어떤 오류가 발생했는지 확인하기 위해 사용
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}