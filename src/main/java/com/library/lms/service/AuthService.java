package com.library.lms.service;

import com.library.lms.dto.auth.AuthResponse;
import com.library.lms.dto.auth.LoginRequest;
import com.library.lms.dto.auth.RegisterRequest;
import com.library.lms.entity.Member;
import com.library.lms.entity.Role;
import com.library.lms.exception.EmailAlreadyExistsException;
import com.library.lms.repository.MemberRepository;
import com.library.lms.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(MemberRepository memberRepository,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtUtil jwtUtil) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("An account with this email already exists");
        }

        // Self-registration always creates a MEMBER account. ADMIN accounts are
        // provisioned directly against the database, so the public register
        // endpoint can never be used to grant admin access.
        Member member = new Member(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                Role.MEMBER
        );
        memberRepository.save(member);

        String token = jwtUtil.generateToken(member.getEmail(), member.getRole().name());
        return new AuthResponse(token, member.getEmail(), member.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("Member not found after authentication"));

        String token = jwtUtil.generateToken(member.getEmail(), member.getRole().name());
        return new AuthResponse(token, member.getEmail(), member.getRole().name());
    }
}
