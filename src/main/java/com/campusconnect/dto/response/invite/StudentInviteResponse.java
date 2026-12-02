package com.campusconnect.dto.response.invite;

import java.time.Instant;

public record StudentInviteResponse(
        Long id,
        String email,
        String fullName,
        String institutionalId,
        Long classId,
        Long batchId,
        boolean otpVerified,
        boolean used,
        Instant expiresAt,
        Instant createdAt
) {}