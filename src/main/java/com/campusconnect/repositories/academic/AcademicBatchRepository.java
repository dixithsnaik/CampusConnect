package com.campusconnect.repositories.academic;

import com.campusconnect.model.AcademicBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcademicBatchRepository extends JpaRepository<AcademicBatch, Long> {
    boolean existsByNameIgnoreCase(String name);

    List<AcademicBatch> findAllByOrderByStartYearDescNameAsc();
}
