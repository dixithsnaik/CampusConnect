package com.campusconnect.repositories.academic;

import com.campusconnect.model.AcademicClass;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicClassRepository extends JpaRepository<AcademicClass, Long> {
}