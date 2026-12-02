package com.campusconnect.controller.academic;

import com.campusconnect.dto.request.academic.CreateAcademicBatchRequest;
import com.campusconnect.dto.request.academic.CreateAcademicClassRequest;
import com.campusconnect.dto.response.academic.AcademicBatchResponse;
import com.campusconnect.dto.response.academic.AcademicCatalogResponse;
import com.campusconnect.dto.response.academic.AcademicClassResponse;
import com.campusconnect.service.academic.AcademicCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${api.prefix}/admin/academic")
@PreAuthorize("hasRole('ADMIN')")
public class AcademicCatalogController {

    private final AcademicCatalogService catalogService;

    public AcademicCatalogController(AcademicCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public AcademicCatalogResponse getCatalog() {
        return catalogService.getCatalog();
    }

    @PostMapping("/batches")
    @ResponseStatus(HttpStatus.CREATED)
    public AcademicBatchResponse createBatch(@Valid @RequestBody CreateAcademicBatchRequest request) {
        return catalogService.createBatch(request);
    }

    @PostMapping("/classes")
    @ResponseStatus(HttpStatus.CREATED)
    public AcademicClassResponse createClass(@Valid @RequestBody CreateAcademicClassRequest request) {
        return catalogService.createClass(request);
    }
}
