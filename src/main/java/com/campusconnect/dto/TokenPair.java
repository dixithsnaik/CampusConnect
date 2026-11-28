package com.campusconnect.dto;

public record TokenPair(
        String accessToken,
        String refreshToken
) {
}