package com.campusconnect.repositories.academic;

import com.campusconnect.dto.response.academic.AcademicClassResponse;
import com.campusconnect.model.AcademicClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AcademicClassRepository extends JpaRepository<AcademicClass, Long> {
    boolean existsByBatch_IdAndClassNameIgnoreCaseAndSectionIgnoreCase(
            Long batchId,
            String branch,
            String section);

    boolean existsByBatchIsNullAndClassNameIgnoreCaseAndSectionIgnoreCase(
            String branch,
            String section);

    @Query("""
            select new com.campusconnect.dto.response.academic.AcademicClassResponse(
                academicClass.id,
                academicBatch.id,
                academicBatch.name,
                academicClass.className,
                academicClass.section
            )
            from AcademicClass academicClass
            left join academicClass.batch academicBatch
            order by academicBatch.startYear desc, academicClass.className, academicClass.section
            """)
    List<AcademicClassResponse> findAllCatalogClasses();
}