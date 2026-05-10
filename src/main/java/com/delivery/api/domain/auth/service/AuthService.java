package com.delivery.api.domain.auth.service;

import com.delivery.api.domain.auth.dto.LoginRequest;
import com.delivery.api.domain.auth.dto.RegisterRequest;
import com.delivery.api.domain.auth.dto.TokenResponse;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.domain.user.repository.UserRepository;
import com.delivery.api.security.jwt.JwtProperties;
import com.delivery.api.security.jwt.JwtTokenProvider;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtTokenProvider tokenProvider;
    private final JwtProperties jwtProps;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TokenResponse login(LoginRequest request) {
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
            User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
            String access = tokenProvider.generateAccessToken(auth);
            String refresh = tokenProvider.generateRefreshToken(request.getEmail());
            return TokenResponse.of(access, refresh, jwtProps.getExpirationMs(), user.getRole());
        } catch (BadCredentialsException ex) {
            throw AppException.of(ErrorCode.INVALID_CREDENTIALS);
        }
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw AppException.of(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw AppException.of(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .role(request.getRole())
                .build();

        userRepository.save(user);
    }
}
