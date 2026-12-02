package com.campusconnect.controller.auth;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campusconnect.dto.request.auth.LoginRequest;
import com.campusconnect.dto.request.auth.RefreshRequest;
import com.campusconnect.dto.request.auth.RegisterRequest;
import com.campusconnect.dto.response.auth.AuthResponse;
import com.campusconnect.dto.response.auth.AuthSessionResponse;
import com.campusconnect.security.AuthCookieManager;
import com.campusconnect.service.auth.AuthService;

@RestController
@RequestMapping("${api.prefix}/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthCookieManager authCookieManager;

    public AuthController(
            AuthService authService,
            AuthCookieManager authCookieManager) {
        this.authService = authService;
        this.authCookieManager = authCookieManager;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthSessionResponse> registerUser(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest servletRequest) {
        AuthResponse response = authService.registerUser(request);
        return authenticatedResponse(HttpStatus.CREATED, response, servletRequest);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthSessionResponse> loginUser(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest) {
        AuthResponse response = authService.loginUser(request);
        return authenticatedResponse(HttpStatus.OK, response, servletRequest);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthSessionResponse> refreshToken(
            @RequestBody(required = false) RefreshRequest request,
            @CookieValue(name = AuthCookieManager.REFRESH_COOKIE, required = false) String refreshCookie,
            HttpServletRequest servletRequest) {
        String refreshToken = refreshCookie;
        if (refreshToken == null || refreshToken.isBlank()) {
            refreshToken = request == null ? null : request.refreshToken();
        }
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token is required");
        }

        AuthResponse response = authService.refreshAccessToken(refreshToken);
        return authenticatedResponse(HttpStatus.OK, response, servletRequest);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = AuthCookieManager.REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest servletRequest) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }

        var response = ResponseEntity.noContent();
        authCookieManager.clearAuthCookies(servletRequest.isSecure())
                .forEach(cookie -> response.header(HttpHeaders.SET_COOKIE, cookie.toString()));
        return response.build();
    }

    private ResponseEntity<AuthSessionResponse> authenticatedResponse(
            HttpStatus status,
            AuthResponse authResponse,
            HttpServletRequest servletRequest) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(status);
        authCookieManager.createAuthCookies(authResponse, servletRequest.isSecure())
                .forEach(cookie -> response.header(HttpHeaders.SET_COOKIE, cookie.toString()));
        return response.body(new AuthSessionResponse(
                authResponse.accessToken(),
                authResponse.refreshToken(),
                authResponse.email(),
                authResponse.role(),
                authResponse.detailsSubmitted()));
    }
}