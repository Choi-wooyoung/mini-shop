package com.example.minishop.config;

// [STEP 3-2-2 | 추가]

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// @Configuration:
// Spring에서 사용할 객체와 설정을 정의하는 클래스임을 나타낸다.
@Configuration
public class PasswordConfig {

    // @Bean:
    // 메서드가 반환한 객체를 Spring이 관리하도록 등록한다.
    // 이후 다른 클래스에서 DI를 통해 전달받아 사용할 수 있다.

    // PasswordEncoder:
    // 비밀번호 해싱과 검증 기능을 정의한 인터페이스

    // BCryptPasswordEncoder:
    // PasswordEncoder 인터페이스를 BCrypt 방식으로 구현한 클래스

    @Bean
    public PasswordEncoder passwordEncoder() {

        // 12: BCrypt의 연산 강도(cost)
        // 값이 클수록 해싱에 더 많은 연산이 필요하다.
        // 무차별 비밀번호 대입 공격을 어렵게 하기 위한 설정
        return new BCryptPasswordEncoder(12);
    }
}