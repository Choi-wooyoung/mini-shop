package com.example.minishop.exception;

import com.example.minishop.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.validation.FieldError;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

// [STEP 3-9-5 | 추가]

// @RestControllerAdvice:
// Controller에서 발생한 예외를 공통으로 처리한다.
// 반환한 객체는 JSON 응답으로 변환할 수 있다.

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger:
    // 서버에서 발생한 상황을 로그로 기록하는 기능

    // LoggerFactory.getLogger():
    // 현재 클래스에서 사용할 Logger 객체를 가져온다.

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ==========================================
    // 1. 프로젝트에서 직접 정의한 예외 처리
    // ==========================================

    // @ExceptionHandler:
    // 지정한 종류의 예외가 발생했을 때
    // 실행할 메서드를 등록하는 어노테이션

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleCustomException(
            CustomException e,
            HttpServletRequest request) {

        // CustomException에 저장된 오류 정보 조회
        ErrorCode errorCode = e.getErrorCode();

        // HttpServletRequest:
        // 현재 HTTP 요청 정보를 담고 있는 객체

        // getRequestURI():
        // 요청 주소의 경로 부분을 가져온다.
        // 예: /api/orders/54

        ErrorResponse response = ErrorResponse.of(
                errorCode,
                request.getRequestURI()
        );

        // 지정된 HTTP 상태 코드와 오류 응답 반환
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }

    // ==========================================
    // 2. 입력값 유효성 검사 오류 처리
    // ==========================================

    // MethodArgumentNotValidException:
    // @Valid 검증에 실패했을 때 발생할 수 있는 예외

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException e,
            HttpServletRequest request) {

        // getBindingResult():
        // 입력값 변환 및 검증 결과를 가져온다.

        // getFieldErrors():
        // 검증에 실패한 필드의 오류 목록을 가져온다.

        List<ErrorResponse.FieldErrorResponse> errors =
                e.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error ->
                                new ErrorResponse.FieldErrorResponse(
                                        error.getField(),
                                        error.getDefaultMessage()
                                )
                        )
                        .toList();

        ErrorCode errorCode = ErrorCode.VALIDATION_FAILED;

        ErrorResponse response = new ErrorResponse(
                Instant.now().toString(),
                errorCode.getStatus().value(),
                errorCode.name(),
                errorCode.getMessage(),
                request.getRequestURI(),
                errors
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }

    // ==========================================
    // 3. 잘못된 JSON 형식 처리
    // ==========================================

    // HttpMessageNotReadableException:
    // 요청 JSON을 Java 객체로 변환하지 못했을 때
    // 발생할 수 있는 예외

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException e,
            HttpServletRequest request) {

        ErrorCode errorCode = ErrorCode.INVALID_JSON;

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ErrorResponse.of(
                        errorCode,
                        request.getRequestURI()
                ));
    }

    // ==========================================
    // 4. 기존 ResponseStatusException 처리
    // ==========================================

    // 기존 Service 코드를 한꺼번에 수정하지 않아도
    // 오류 응답 형식을 통일할 수 있도록 한다.

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException e,
            HttpServletRequest request) {

        int status = e.getStatusCode().value();

        // switch 표현식:
        // 상태 코드에 해당하는 오류 종류를 선택한다.

        ErrorCode errorCode = switch (status) {
            case 400 -> ErrorCode.BAD_REQUEST;
            case 401 -> ErrorCode.UNAUTHORIZED;
            case 403 -> ErrorCode.FORBIDDEN;
            case 404 -> ErrorCode.NOT_FOUND;
            case 409 -> ErrorCode.CONFLICT;
            default -> null;
        };

        return buildHttpError(
                status,
                errorCode,
                e.getHeaders(),
                request
        );
    }

    // ==========================================
    // 5. 예상하지 못한 예외 처리
    // ==========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception e,
            HttpServletRequest request) {

        // instanceof:
        // 해당 객체가 특정 자료형인지 확인하는 연산자

        // Spring 자체에서 발생시킨 HTTP 관련 오류라면
        // 기존 HTTP 상태 코드와 Header를 유지한다.

        if (e instanceof org.springframework.web.ErrorResponse error) {

            int status = error.getStatusCode().value();

            return buildHttpError(
                    status,
                    null,
                    error.getHeaders(),
                    request
            );
        }

        // log.error():
        // 서버 내부 오류를 로그에 기록한다.
        // 마지막 인자인 e를 통해 예외 발생 위치도 확인 가능
        // 사용자의 비밀번호나 토큰은 직접 기록하지 않는다.

        log.error(
                "Unexpected server error. path={}",
                request.getRequestURI(),
                e
        );

        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;

        // 실제 예외 내용은 사용자에게 노출하지 않는다.
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ErrorResponse.of(
                        errorCode,
                        request.getRequestURI()
                ));
    }

    // ==========================================
    // 6. 공통 HTTP 오류 응답 생성
    // ==========================================

    // private:
    // GlobalExceptionHandler 내부에서만 사용하는 메서드

    private ResponseEntity<ErrorResponse> buildHttpError(
            int status,
            ErrorCode errorCode,
            org.springframework.http.HttpHeaders headers,
            HttpServletRequest request) {

        // 삼항 연산자:
        // 조건 ? 참일 때의 값 : 거짓일 때의 값

        String code = errorCode != null
                ? errorCode.name()
                : "HTTP_" + status;

        String message = errorCode != null
                ? errorCode.getMessage()
                : status >= 500
                ? "서버 내부 오류가 발생했습니다."
                : "요청을 처리할 수 없습니다.";

        ErrorResponse response = new ErrorResponse(
                Instant.now().toString(),
                status,
                code,
                message,
                request.getRequestURI(),
                List.of()
        );

        return ResponseEntity
                .status(status)
                .headers(headers)
                .body(response);
    }
}