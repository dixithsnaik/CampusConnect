package com.campusconnect.dto.request.invite;

import jakarta.validation.constraints.NotBlank;

public record SendInviteOtpRequest(
        @NotBlank(message = "Invite token is required")
        String token
) {}