package com.campusconnect.security;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.campusconnect.dto.response.auth.AuthResponse;

@Component
public class AuthCookieManager {
    public static final String ACCESS_COOKIE = "campusconnect_access";
    public static final String REFRESH_COOKIE = "campusconnect_refresh";
    public static final String ROLE_COOKIE = "campusconnect_role";
    public static final String DETAILS_SUBMITTED_COOKIE = "campusconnect_details_submitted";

    private final String apiPrefix;
    private final long accessExpiration;
    private final long refreshExpiration;

    public AuthCookieManager(
            @Value("${api.prefix}") String apiPrefix,
            @Value("${jwt.access-expiration}") long accessExpiration,
            @Value("${jwt.refresh-expiration}") long refreshExpiration) {
        this.apiPrefix = apiPrefix;
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    public List<ResponseCookie> createAuthCookies(AuthResponse authResponse, boolean secure) {
        return List.of(
                authCookie(ACCESS_COOKIE, authResponse.accessToken(), apiPrefix, secure, accessExpiration, true),
                authCookie(REFRESH_COOKIE, authResponse.refreshToken(), apiPrefix, secure, refreshExpiration, true),
                authCookie(ROLE_COOKIE, authResponse.role(), "/", secure, refreshExpiration, false),
                createDetailsSubmittedCookie(authResponse.detailsSubmitted(), secure)
        );
    }

    public ResponseCookie createDetailsSubmittedCookie(boolean detailsSubmitted, boolean secure) {
        return authCookie(
                DETAILS_SUBMITTED_COOKIE,
                Boolean.toString(detailsSubmitted),
                "/",
                secure,
                refreshExpiration,
                false);
    }

    public List<ResponseCookie> clearAuthCookies(boolean secure) {
        return List.of(
                authCookie(ACCESS_COOKIE, "", apiPrefix, secure, 0, true),
                authCookie(REFRESH_COOKIE, "", apiPrefix, secure, 0, true),
                authCookie(ROLE_COOKIE, "", "/", secure, 0, false),
                authCookie(DETAILS_SUBMITTED_COOKIE, "", "/", secure, 0, false)
        );
    }

    private ResponseCookie authCookie(
            String name,
            String value,
            String path,
            boolean secure,
            long maxAgeMillis,
            boolean httpOnly) {
        return ResponseCookie.from(name, value)
                .httpOnly(httpOnly)
                .secure(secure)
                .sameSite("Lax")
                .path(path)
                .maxAge(Duration.ofMillis(maxAgeMillis))
                .build();
    }
}
