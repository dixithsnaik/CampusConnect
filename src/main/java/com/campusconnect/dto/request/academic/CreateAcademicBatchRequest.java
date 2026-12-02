package com.campusconnect.dto.request.academic;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateAcademicBatchRequest(
        @NotNull(message = "Start year is required")
        @Min(value = 1900, message = "Start year must be 1900 or later")
        @Max(value = 2200, message = "Start year must be 2200 or earlier")
        Integer startYear,

        @NotNull(message = "End year is required")
        @Min(value = 1900, message = "End year must be 1900 or later")
        @Max(value = 2200, message = "End year must be 2200 or earlier")
        Integer endYear,

        @NotNull(message = "Graduation date is required")
        LocalDate graduationDate
) {}
