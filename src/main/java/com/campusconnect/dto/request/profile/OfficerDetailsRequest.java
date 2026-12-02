package com.campusconnect.dto.request.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OfficerDetailsRequest(
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phoneNumber,

        @NotBlank(message = "Department is required")
        @Size(max = 150, message = "Department must be at most 150 characters")
        String department,

        @Size(max = 150, message = "Designation must be at most 150 characters")
        String designation
) {
}
