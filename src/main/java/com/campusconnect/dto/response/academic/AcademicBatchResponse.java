package com.campusconnect.dto.response.academic;

import java.time.LocalDate;

public record AcademicBatchResponse(
        Long id,
        String name,
        Integer startYear,
        Integer endYear,
        LocalDate graduationDate
) {}
