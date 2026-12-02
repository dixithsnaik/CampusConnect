package com.campusconnect.dto.request.academic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAcademicClassRequest(
        @NotBlank(message = "Branch is required")
        @Size(max = 100, message = "Branch must be at most 100 characters")
        String branch,

        @NotBlank(message = "Section is required")
        @Size(max = 50, message = "Section must be at most 50 characters")
        String section
) {}
