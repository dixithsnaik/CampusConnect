package com.campusconnect.repositories.user;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campusconnect.model.UserRole;
import com.campusconnect.model.UserRoleType;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    List<UserRole> findAllByUser_Id(Long userId);
    boolean existsByRoleName(UserRoleType roleName);
}
