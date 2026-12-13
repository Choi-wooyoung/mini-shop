package com.example.minishop.dto;

import com.example.minishop.exception.ErrorCode;

import java.time.Instant;
import java.util.List;

// [STEP 3-9-4 | 추가]
// 오류 응답 형식을 통일하기 위한 DTO

public record ErrorResponse(

        // 오류 발생 시간
        String timestamp,

        // HTTP 상태 코드
        int status,

        // 프로젝트에서 정의한 오류 코드
        String code,

        // 사용자에게 전달할 메시지
        String message,

        // 오류가 발생한 요청 경로
        String path,

        // 입력값 검증 오류 목록
        List<FieldErrorResponse> errors

) {

    // 중첩 record:
    // 어떤 입력 항목에서 어떤 오류가 발생했는지 저장한다.
    public record FieldErrorResponse(
            String field,
            String message
    ) {
    }

    // [STEP 3-9-4 | 추가]
    // ErrorCode를 ErrorResponse 객체로 변환하는 메서드

    public static ErrorResponse of(
            ErrorCode errorCode,
            String path) {

        // Instant.now():
        // 현재 시간을 UTC 기준으로 가져온다.

        // toString():
        // 시간을 ISO-8601 문자열 형식으로 변환한다.

        // value():
        // HttpStatus의 실제 정수 상태 코드를 가져온다.
        // 예: NOT_FOUND -> 404

        // List.of():
        // 전달할 상세 오류가 없으므로 빈 리스트를 생성한다.

        return new ErrorResponse(
                Instant.now().toString(),
                errorCode.getStatus().value(),
                errorCode.name(),
                errorCode.getMessage(),
                path,
                List.of()
        );
    }
}