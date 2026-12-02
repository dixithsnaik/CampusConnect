package com.campusconnect.dto.request.auth;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "Name is required")
    String name,
    
    @Pattern(
        regexp = "^[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$",
        message = "Invalid email format"
    )
    String email, 
    
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    String phoneNumber,
    
    @NotBlank (message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    String password,
    
    @NotBlank(message = "Identity type is required")
    @Pattern(
        regexp = "^(STUDENT|OFFICER)$",
        message = "Identity type must be either STUDENT or OFFICER"
    )
    String identityType,

    @NotBlank(message = "Institutional ID is required")
    String institutionalId,

    // OPTIONAL: Null is allowed, but if sent, must be a valid URL
    @URL(message = "Invalid resume URL")
    String resumeUrl,

    @URL(message = "Invalid LinkedIn URL")
    String linkedinUrl,

    @URL(message = "Invalid GitHub URL")
    String githubUrl,

    @Size(max = 150, message = "Department must be at most 150 characters")
    String department,

    @Size(max = 150, message = "Designation must be at most 150 characters")
    String designation
) {
}
