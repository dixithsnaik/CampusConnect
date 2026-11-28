package com.campusconnect.service.auth;

import com.campusconnect.model.User;
import com.campusconnect.repositories.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.campusconnect.dto.auth.RegisterRequest;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registerUser(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        if (userRepository.existsByIdentityTypeAndInstitutionalId(
                request.identityType(), request.institutionalId().trim())) {
            throw new IllegalArgumentException("Institutional ID is already registered");
        }
        User user = User.builder()
                .name(request.name().trim())
                .email(email)
                .phoneNumber(request.phoneNumber())
                .passwordHash(passwordEncoder.encode(request.password()))
                .identityType(request.identityType())
                .institutionalId(request.institutionalId().trim())
                .resumeUrl(request.resumeUrl())
                .build();

        userRepository.save(user); // Actually inserts the row into PostgreSQL
    }

}

