package com.campusconnect.dto.request.profile;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentDetailsRequest(
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phoneNumber,

        @Size(max = 150, message = "Department must be at most 150 characters")
        String department,

        @URL(message = "Invalid resume URL")
        String resumeUrl,

        @URL(message = "Invalid LinkedIn URL")
        String linkedinUrl,

        @URL(message = "Invalid GitHub URL")
        String githubUrl
) {
    public StudentDetailsRequest(
            String phoneNumber,
            String resumeUrl,
            String linkedinUrl,
            String githubUrl) {
        this(phoneNumber, null, resumeUrl, linkedinUrl, githubUrl);
    }
}
