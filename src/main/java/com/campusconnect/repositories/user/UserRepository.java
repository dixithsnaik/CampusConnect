package com.campusconnect.repositories.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campusconnect.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    boolean existsByIdentityTypeAndInstitutionalId(String identityType, String institutionalId);
    Optional<User> findByEmail(String email);
    
}
