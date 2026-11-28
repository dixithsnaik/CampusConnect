package com.campusconnect.dao;

import com.campusconnect.models.IdentityType;
import com.campusconnect.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByIdentityTypeAndInstitutionalId(IdentityType identityType, String institutionalId);
}