package com.campusconnect.service.auth;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.campusconnect.dto.request.auth.LoginRequest;
import com.campusconnect.dto.request.auth.RegisterRequest;
import com.campusconnect.dto.response.auth.AuthResponse;
import com.campusconnect.model.RefreshToken;
import com.campusconnect.model.Officer;
import com.campusconnect.model.Student;
import com.campusconnect.model.User;
import com.campusconnect.model.UserRole;
import com.campusconnect.model.UserRoleType;
import com.campusconnect.repositories.user.OfficerRepository;
import com.campusconnect.repositories.user.StudentRepository;
import com.campusconnect.repositories.user.UserRepository;
import com.campusconnect.repositories.user.UserRoleRepository;
import com.campusconnect.security.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final OfficerRepository officerRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse registerUser(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        String institutionalId = request.institutionalId().trim();
        boolean institutionalIdExists = request.identityType().equals("STUDENT")
                ? studentRepository.existsByInstitutionalId(institutionalId)
                : officerRepository.existsByInstitutionalId(institutionalId);
        if (institutionalIdExists) {
            throw new IllegalArgumentException("Institutional ID is already registered");
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();

        User savedUser = userRepository.save(user);
        UserRoleType initialRole = UserRoleType.valueOf(request.identityType());
        userRoleRepository.save(UserRole.builder()
                .user(savedUser)
                .roleName(initialRole)
                .build());

        if (initialRole == UserRoleType.STUDENT) {
            studentRepository.save(Student.builder()
                    .user(savedUser)
                    .fullName(request.name().trim())
                    .phoneNumber(request.phoneNumber())
                    .institutionalId(institutionalId)
                    .resumeUrl(request.resumeUrl())
                    .build());
        } else {
            officerRepository.save(Officer.builder()
                    .user(savedUser)
                    .fullName(request.name().trim())
                    .phoneNumber(request.phoneNumber())
                    .institutionalId(institutionalId)
                    .build());
        }

        String accessToken = jwtUtil.generateAccessToken(savedUser, List.of(initialRole.name()));
        String refreshToken = refreshTokenService.createRefreshToken(savedUser);

        return new AuthResponse(
                accessToken,
                refreshToken,
                savedUser.getEmail(),
                initialRole.name()
        );
    }

    @Transactional
    public AuthResponse loginUser(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        List<String> roles = getRoles(user);
        String accessToken = jwtUtil.generateAccessToken(user, roles);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getEmail(),
                primaryRole(roles)
        );
    }

    @Transactional
    public AuthResponse refreshAccessToken(String rawRefreshToken) {
        RefreshToken tokenEntity = refreshTokenService.verifyRefreshToken(rawRefreshToken);
        User user = tokenEntity.getUser();

        refreshTokenService.revokeToken(rawRefreshToken);
        List<String> roles = getRoles(user);
        String newAccessToken = jwtUtil.generateAccessToken(user, roles);
        String newRefreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                newAccessToken,
                newRefreshToken,
                user.getEmail(),
                primaryRole(roles)
        );
    }

    private List<String> getRoles(User user) {
        List<String> roles = userRoleRepository.findAllByUser_Id(user.getId()).stream()
                .map(userRole -> userRole.getRoleName().name())
                .toList();
        if (roles.isEmpty()) {
            throw new IllegalStateException("User has no assigned roles");
        }
        return roles;
    }

    private String primaryRole(List<String> roles) {
        return List.of("ADMIN", "PO", "APS", "PS", "OFFICER", "STUDENT").stream()
                .filter(roles::contains)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("User has no assigned roles"));
    }
}