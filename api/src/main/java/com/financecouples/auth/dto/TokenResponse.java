package com.financecouples.auth.dto;

import com.financecouples.user.dto.UserResponse;

/** Resposta de login/registro/refresh. O refresh token vai no cookie httpOnly, não aqui. */
public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user) {

    public static TokenResponse bearer(String accessToken, long expiresInSeconds, UserResponse user) {
        return new TokenResponse(accessToken, "Bearer", expiresInSeconds, user);
    }
}
