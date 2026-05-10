package com.delivery.api.domain.auth.dto;

import com.delivery.api.domain.user.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TokenResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private Role role;

    public static TokenResponse of(String access, String refresh, long expiresIn, Role role) {
        return TokenResponse.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .role(role)
                .build();
    }
}
