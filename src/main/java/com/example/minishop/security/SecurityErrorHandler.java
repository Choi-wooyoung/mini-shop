package com.example.minishop.security;

import com.example.minishop.dto.ErrorResponse;
import com.example.minishop.exception.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import org.springframework.security.oauth2.server.resource.web
        .BearerTokenAuthenticationEntryPoint;

import org.springframework.security.oauth2.server.resource.web.access
        .BearerTokenAccessDeniedHandler;

import org.springframework.stereotype.Component;
import org.springframework.http.MediaType;

// Jackson 3:
// Java 객체와 JSON을 서로 변환하는 라이브러리
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

// [STEP 3-10-1 | 추가]

// @Component:
// Spring이 해당 클래스의 객체를 생성하고 Bean으로 관리한다.

// AuthenticationEntryPoint:
// 인증 실패 시 실행할 기능을 정의한 인터페이스

// AccessDeniedHandler:
// 접근 권한이 부족할 때 실행할 기능을 정의한 인터페이스

// implements:
// 인터페이스에서 요구하는 메서드를 구현하겠다는 의미

@Component
public class SecurityErrorHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    // JsonMapper:
    // ErrorResponse 객체를 JSON 문자열로 변환하기 위해 사용
    private final JsonMapper jsonMapper;

    // Spring Security의 기존 인증 오류 처리기
    // HTTP 상태 코드와 WWW-Authenticate 헤더 처리 유지
    private final BearerTokenAuthenticationEntryPoint
            authenticationEntryPoint =
            new BearerTokenAuthenticationEntryPoint();

    // Spring Security의 기존 권한 오류 처리기
    private final BearerTokenAccessDeniedHandler
            accessDeniedHandler =
            new BearerTokenAccessDeniedHandler();

    // 생성자 주입(DI)
    // Spring이 관리하는 JsonMapper 객체를 전달받는다.
    public SecurityErrorHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    // ==========================================
    // 1. 인증 실패 처리
    // ==========================================

    // @Override:
    // 인터페이스에서 정의한 메서드를 재정의한다.

    // commence():
    // 인증이 필요하거나 인증에 실패했을 때 실행된다.

    // AuthenticationException:
    // 인증 실패 정보를 담고 있는 예외 객체

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException e
    ) throws IOException {

        // Spring Security의 기존 인증 오류 처리 실행
        authenticationEntryPoint.commence(
                request,
                response,
                e
        );

        // 잘못된 인증 요청은 400이 발생할 수도 있으므로
        // 기존 처리기가 설정한 HTTP 상태를 확인한다.

        ErrorCode errorCode = response.getStatus() == 400
                ? ErrorCode.BAD_REQUEST
                : ErrorCode.UNAUTHORIZED;

        writeErrorResponse(request, response, errorCode);
    }

    // ==========================================
    // 2. 접근 권한 부족 처리
    // ==========================================

    // handle():
    // 인증된 사용자가 허용되지 않은 기능에
    // 접근하려고 할 때 실행된다.

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException e
    ) throws IOException {

        // 기존 Spring Security 권한 오류 처리 유지
        accessDeniedHandler.handle(
                request,
                response,
                e
        );

        writeErrorResponse(
                request,
                response,
                ErrorCode.FORBIDDEN
        );
    }

    // ==========================================
    // 3. 공통 JSON 응답 생성
    // ==========================================

    private void writeErrorResponse(
            HttpServletRequest request,
            HttpServletResponse response,
            ErrorCode errorCode
    ) throws IOException {

        // isCommitted():
        // HTTP 응답이 이미 클라이언트로 전송되기
        // 시작했는지 확인하는 메서드

        // 이미 전송된 응답은 다시 수정하지 않는다.
        if (response.isCommitted()) {
            return;
        }

        // setStatus():
        // HTTP 응답 상태 코드 설정
        response.setStatus(
                errorCode.getStatus().value()
        );

        // setContentType():
        // 응답 본문이 JSON 형식이라는 것을 명시한다.
        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        // setCharacterEncoding():
        // 한글이 깨지지 않도록 UTF-8 인코딩 설정
        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        // 이전 단계에서 만든 공통 오류 응답 객체 생성
        ErrorResponse errorResponse =
                ErrorResponse.of(
                        errorCode,
                        request.getRequestURI()
                );

        // writeValueAsString():
        // Java 객체를 JSON 문자열로 변환하는 메서드
        String json =
                jsonMapper.writeValueAsString(errorResponse);

        // getWriter():
        // HTTP 응답 본문에 데이터를 작성할 수 있는 객체 반환

        // write():
        // 변환한 JSON 문자열을 HTTP 응답 본문에 작성

        response.getWriter().write(json);
    }
}