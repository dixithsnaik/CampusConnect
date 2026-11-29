package com.campusconnect.repositories.user;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campusconnect.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByInstitutionalId(String institutionalId);
}
