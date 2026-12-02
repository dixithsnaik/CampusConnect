package com.campusconnect.dto.request.invite;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyInviteOtpRequest(
        @NotBlank(message = "Invite token is required")
        String token,

        @NotBlank(message = "OTP is required")
        @Pattern(regexp = "^\\d{6}$", message = "OTP must be 6 digits")
        String otp
) {}
