package com.example.minishop.repository;

// [STEP 3-1-3 | 추가]

import com.example.minishop.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 회원 정보를 조회하고 저장하는 Repository
public interface MemberRepository
        extends JpaRepository<Member, Long> {

    // existsByEmail():
    // 입력한 이메일이 DB에 존재하는지 확인
    // 존재하면 true, 없으면 false 반환
    // 회원가입 시 이메일 중복 검사에 사용

    boolean existsByEmail(String email);

    // findByEmail():
    // 이메일과 일치하는 회원 정보를 조회
    // 로그인 시 회원을 찾기 위해 사용

    // Optional:
    // 조회 결과가 존재하지 않을 가능성을 표현

    Optional<Member> findByEmail(String email);
}