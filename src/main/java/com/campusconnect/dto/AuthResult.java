package com.campusconnect.dto;

public record AuthResult(
        AuthResponse response,
        String refreshToken
) {
}