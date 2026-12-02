package com.campusconnect.dto.response.auth;

public record AuthSessionResponse(
        String accessToken,
        String refreshToken,
        String email,
        String role,
        boolean isDetailsSubmitted
) {
}
