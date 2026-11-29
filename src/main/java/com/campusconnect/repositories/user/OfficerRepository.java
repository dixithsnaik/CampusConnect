package com.campusconnect.repositories.user;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campusconnect.model.Officer;

public interface OfficerRepository extends JpaRepository<Officer, Long> {
    boolean existsByInstitutionalId(String institutionalId);
}
