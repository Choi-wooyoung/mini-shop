package com.example.minishop.service;

// [STEP 3-2-2 | 추가]

import com.example.minishop.domain.Member;
import com.example.minishop.dto.MemberRegisterRequest;
import com.example.minishop.dto.MemberResponse;
import com.example.minishop.repository.MemberRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

// [STEP 3-4-2 | 추가]

import com.example.minishop.dto.LoginRequest;
import com.example.minishop.dto.LoginResponse;

import java.util.UUID;

@Service
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // [STEP 3-6-4 | 수정]
    // 기존 JwtService 대신 RefreshTokenService 사용
    // Access Token과 Refresh Token을 함께 발급한다.
    private final RefreshTokenService refreshTokenService;

    private final String dummyPasswordHash;

    // [STEP 3-6-4 | 수정]
    public AuthService(
            MemberRepository memberRepository,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService) {

        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;

        this.dummyPasswordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );
    }

    // [STEP 3-2-2 | 추가]
    // 기존 회원가입 기능 유지

    @Transactional
    public MemberResponse register(
            MemberRegisterRequest request) {

        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        String password = request.password();

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes."
            );
        }

        if (memberRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists."
            );
        }

        String passwordHash =
                passwordEncoder.encode(password);

        Member member = new Member(
                email,
                passwordHash,
                request.name().strip()
        );

        try {

            Member savedMember =
                    memberRepository.saveAndFlush(member);

            return MemberResponse.from(savedMember);

        } catch (DataIntegrityViolationException e) {

            Throwable cause = e.getMostSpecificCause();

            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1062) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exists."
                );
            }

            throw e;
        }
    }

    // [STEP 3-4-2 | 추가]
    // [STEP 3-6-4 | 수정]
    //
    // 기존에는 회원 정보만 조회하므로 readOnly = true였지만
    // 이제는 Refresh Token을 DB에 저장해야 하므로
    // 일반 Transaction으로 변경한다.

    @Transactional
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        String password = request.password();

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes."
            );
        }

        Member member = memberRepository
                .findByEmail(email)
                .orElse(null);

        String passwordHash = member != null
                ? member.getPasswordHash()
                : dummyPasswordHash;

        boolean passwordMatches = passwordEncoder.matches(
                password,
                passwordHash
        );

        if (member == null || !passwordMatches) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password."
            );
        }

        // [STEP 3-6-4 | 수정]
        // 로그인 성공 시 두 종류의 토큰 발급
        return refreshTokenService.issue(member);
    }

    // [STEP 3-5-4 | 추가]
    // 기존 내 정보 조회 기능 유지

    @Transactional(readOnly = true)
    public MemberResponse getMyInfo(Long memberId) {

        Member member = memberRepository
                .findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Member not found."
                ));

        return MemberResponse.from(member);
    }
}