package com.campusconnect.dto.response.profile;

import java.util.List;

public record ProfilePageResponse(
        String name,
        String email,
        String phoneNumber,
        String department,
        String designation,
        String profilePictureUrl,
        String resumeName,
        String resumeUrl,
        String linkedinUrl,
        String githubUrl,
        List<String> appliedRoles
) {
}
