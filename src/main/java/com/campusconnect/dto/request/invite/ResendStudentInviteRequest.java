package com.campusconnect.dto.request.invite;

import jakarta.validation.constraints.Pattern;

public record ResendStudentInviteRequest(
        @Pattern(
                regexp = "^[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$",
                message = "Invalid email format"
        )
        String email
) {}
