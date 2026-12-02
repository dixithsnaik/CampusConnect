package com.campusconnect.dto.response.academic;

import java.util.List;

public record AcademicCatalogResponse(
        List<AcademicBatchResponse> batches,
        List<AcademicClassResponse> classes
) {}
