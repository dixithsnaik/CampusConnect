package com.campusconnect.dto.response.academic;

public record AcademicClassResponse(
        Long id,
        Long batchId,
        String batchName,
        String branch,
        String section
) {}
