package com.campusconnect.dto.response.invite;

public record StudentInviteClassOptionResponse(
        Long classId,
        Long batchId,
        String branch,
        String batch,
        String section
) {}
