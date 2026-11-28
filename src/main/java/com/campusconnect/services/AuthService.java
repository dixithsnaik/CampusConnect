package com.campusconnect.services;

import com.campusconnect.dao.RefreshTokenRepository;
import com.campusconnect.dao.UserRepository;
import com.campusconnect.dto.AuthResponse;
import com.campusconnect.dto.AuthResult;
import com.campusconnect.dto.LoginRequest;
import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.TokenPair;
import com.campusconnect.exceptions.DuplicateAccountException;
import com.campusconnect.models.IdentityType;
import com.campusconnect.models.RefreshToken;
import com.campusconnect.models.User;
import com.campusconnect.utils.Auth;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Auth auth;

    public AuthService(
            RefreshTokenRepository refreshTokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Auth auth
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auth = auth;
    }

  @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String normalizedInstitutionalId = request.getInstitutionalId().trim().toUpperCase(Locale.ROOT);

        IdentityType identityType;
        try {
            identityType = IdentityType.valueOf(request.getIdentityType().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid identity type. Must be STUDENT or EMPLOYEE");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateAccountException("Email is already registered");
        }

        if (userRepository.existsByIdentityTypeAndInstitutionalId(identityType, normalizedInstitutionalId)) {
            throw new DuplicateAccountException("Institutional ID is already registered for this identity type");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(normalizedEmail);
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setIdentityType(identityType);
        user.setInstitutionalId(normalizedInstitutionalId);
        user.setResumeUrl(request.getResumeUrl());

        User savedUser = userRepository.save(user);

        String accessToken = auth.generateAccessToken(String.valueOf(savedUser.getId()));
        String rawRefreshToken = createRefreshToken(savedUser);

        return new AuthResponse(
                accessToken,
                rawRefreshToken,
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getName()
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String accessToken = auth.generateAccessToken(String.valueOf(user.getId()));
        String rawRefreshToken = createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                rawRefreshToken,
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }

    @Transactional
    public String createRefreshToken(User user) {
        String rawToken = auth.generateRefreshToken();
        String tokenHash = auth.hashRefreshToken(rawToken);
        Instant expiresAt = auth.getRefreshTokenExpiry();

        RefreshToken refreshToken = new RefreshToken(user, tokenHash, expiresAt);
        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public TokenPair rotateRefreshToken(String rawRefreshToken) {
        String tokenHash = auth.hashRefreshToken(rawRefreshToken);

        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        User user = existingToken.getUser();

        if (existingToken.isRevoked()) {
            List<RefreshToken> activeTokens = refreshTokenRepository.findAllByUserAndRevokedFalse(user);
            activeTokens.forEach(t -> t.setRevoked(true));
            refreshTokenRepository.saveAll(activeTokens);
            throw new IllegalArgumentException("Refresh token has already been revoked");
        }

        if (existingToken.getExpiresAt().isBefore(Instant.now())) {
            existingToken.setRevoked(true);
            refreshTokenRepository.save(existingToken);
            throw new IllegalArgumentException("Refresh token has expired");
        }

        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        String newAccessToken = auth.generateAccessToken(String.valueOf(user.getId()));
        String newRawRefreshToken = createRefreshToken(user);

        return new TokenPair(newAccessToken, newRawRefreshToken);
    }

    @Transactional
    public void revokeRefreshToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }

        String tokenHash = auth.hashRefreshToken(rawRefreshToken);

        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            if (!token.isRevoked()) {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            }
        });
    }

    @Transactional
    public void revokeAllUserTokens(User user) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findAllByUserAndRevokedFalse(user);
        activeTokens.forEach(token -> token.setRevoked(true));
        refreshTokenRepository.saveAll(activeTokens);
    }
    
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void deleteExpiredRefreshTokens() {
        refreshTokenRepository.deleteByExpiresAtBefore(Instant.now());
    }
}
