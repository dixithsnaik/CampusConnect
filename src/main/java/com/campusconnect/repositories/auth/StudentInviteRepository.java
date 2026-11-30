package com.campusconnect.repositories.auth;

import com.campusconnect.model.StudentInvite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentInviteRepository extends JpaRepository<StudentInvite, Long> {
    Optional<StudentInvite> findByInviteTokenHash(String inviteTokenHash);
    boolean existsByEmailAndUsedFalse(String email);
    boolean existsByEmailAndUsedFalseAndIdNot(String email, Long id);
    boolean existsByInstitutionalIdAndUsedFalse(String institutionalId);
}