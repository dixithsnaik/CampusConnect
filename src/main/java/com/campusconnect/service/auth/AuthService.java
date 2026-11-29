package com.campusconnect.service.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.campusconnect.dto.request.auth.LoginRequest;
import com.campusconnect.dto.request.auth.RegisterRequest;
import com.campusconnect.dto.response.auth.AuthResponse;
import com.campusconnect.model.RefreshToken;
import com.campusconnect.model.User;
import com.campusconnect.repositories.user.UserRepository;
import com.campusconnect.security.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse registerUser(RegisterRequest request) {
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

        User savedUser = userRepository.save(user);

        String accessToken = jwtUtil.generateAccessToken(savedUser);
        String refreshToken = refreshTokenService.createRefreshToken(savedUser);

        return new AuthResponse(
                accessToken,
                refreshToken,
                savedUser.getEmail(),
                savedUser.getIdentityType()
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

        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getEmail(),
                user.getIdentityType()
        );
    }

    @Transactional
    public AuthResponse refreshAccessToken(String rawRefreshToken) {
        RefreshToken tokenEntity = refreshTokenService.verifyRefreshToken(rawRefreshToken);
        User user = tokenEntity.getUser();

        refreshTokenService.revokeToken(rawRefreshToken);
        String newAccessToken = jwtUtil.generateAccessToken(user);
        String newRefreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                newAccessToken,
                newRefreshToken,
                user.getEmail(),
                user.getIdentityType()
        );
    }
}