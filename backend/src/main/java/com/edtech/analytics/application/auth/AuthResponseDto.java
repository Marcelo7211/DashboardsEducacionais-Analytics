package com.edtech.analytics.application.auth;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        Long expiresInMs,
        UserSessionDto user
) {
}
