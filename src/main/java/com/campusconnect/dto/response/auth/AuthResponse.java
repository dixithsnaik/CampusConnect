package com.campusconnect.dto.response.auth;



    public record AuthResponse (
        String  accessToken,
        String refreshToken,
        String email,
        String role,
        boolean detailsSubmitted
    ) {
    }


