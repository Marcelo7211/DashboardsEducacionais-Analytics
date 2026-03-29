package com.edtech.analytics.application.auth;

public record UserSessionDto(
        Long id,
        String name,
        String email,
        String role
) {
}
