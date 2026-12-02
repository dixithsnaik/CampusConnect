package com.campusconnect.service.academic;

import com.campusconnect.dto.request.academic.CreateAcademicBatchRequest;
import com.campusconnect.dto.request.academic.CreateAcademicClassRequest;
import com.campusconnect.dto.response.academic.AcademicBatchResponse;
import com.campusconnect.dto.response.academic.AcademicCatalogResponse;
import com.campusconnect.dto.response.academic.AcademicClassResponse;
import com.campusconnect.model.AcademicBatch;
import com.campusconnect.model.AcademicClass;
import com.campusconnect.repositories.academic.AcademicBatchRepository;
import com.campusconnect.repositories.academic.AcademicClassRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicCatalogService {

    private final AcademicBatchRepository batchRepository;
    private final AcademicClassRepository classRepository;

    public AcademicCatalogService(
            AcademicBatchRepository batchRepository,
            AcademicClassRepository classRepository) {
        this.batchRepository = batchRepository;
        this.classRepository = classRepository;
    }

    @Transactional(readOnly = true)
    public AcademicCatalogResponse getCatalog() {
        return new AcademicCatalogResponse(
                batchRepository.findAllByOrderByStartYearDescNameAsc().stream()
                        .map(this::toResponse)
                        .toList(),
                classRepository.findAllCatalogClasses());
    }

    @Transactional
    public AcademicBatchResponse createBatch(CreateAcademicBatchRequest request) {
        if (request.endYear() < request.startYear()) {
            throw new IllegalArgumentException("End year must be the same as or later than start year");
        }
        String name = request.startYear() + "-" + request.endYear();
        if (batchRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("A batch with this name already exists");
        }

        AcademicBatch batch = batchRepository.save(AcademicBatch.builder()
                .name(name)
                .startYear(request.startYear())
                .endYear(request.endYear())
                .graduationDate(request.graduationDate())
                .build());
        return toResponse(batch);
    }

    @Transactional
    public AcademicClassResponse createClass(CreateAcademicClassRequest request) {
        String branch = request.branch().trim();
        String section = request.section().trim();
        if (classRepository.existsByBatchIsNullAndClassNameIgnoreCaseAndSectionIgnoreCase(branch, section)) {
            throw new IllegalArgumentException("This branch and section already exist");
        }

        AcademicClass academicClass = classRepository.save(AcademicClass.builder()
                .className(branch)
                .section(section)
                .build());
        return new AcademicClassResponse(
                academicClass.getId(),
                null,
                null,
                academicClass.getClassName(),
                academicClass.getSection());
    }

    private AcademicBatchResponse toResponse(AcademicBatch batch) {
        return new AcademicBatchResponse(
                batch.getId(),
                batch.getName(),
                batch.getStartYear(),
                batch.getEndYear(),
                batch.getGraduationDate());
    }
}
