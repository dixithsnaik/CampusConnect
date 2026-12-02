package com.campusconnect.dto.request.profile;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most 255 characters")
        String name,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phoneNumber,

        @NotBlank(message = "Department is required")
        @Size(max = 150, message = "Department must be at most 150 characters")
        String department,

        @Size(max = 150, message = "Designation must be at most 150 characters")
        String designation,

        @URL(message = "Invalid profile picture URL")
        String profilePictureUrl,

        @URL(message = "Invalid resume URL")
        String resumeUrl,

        @URL(message = "Invalid LinkedIn URL")
        String linkedinUrl,

        @URL(message = "Invalid GitHub URL")
        String githubUrl
) {
}
