package com.campusconnect.dto.request.invite;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record StudentInviteItemRequest(
        @NotBlank(message = "Email is required")
        @Pattern(
                regexp = "^[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$",
                message = "Invalid email format"
        )
        String email,

        @NotBlank(message = "Full name is required")
        String fullName,

        @NotBlank(message = "Institutional ID is required")
        String institutionalId,

        @NotNull(message = "Class ID is required")
        Long classId,

        @NotNull(message = "Batch ID is required")
        Long batchId
) {}