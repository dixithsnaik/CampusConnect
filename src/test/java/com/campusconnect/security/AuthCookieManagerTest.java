package com.campusconnect.security;

import com.campusconnect.dto.response.auth.AuthResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthCookieManagerTest {
    @Test
    void storesTokensInHttpOnlyCookiesAndRoleInReadableCookie() {
        AuthCookieManager cookieManager = new AuthCookieManager("/api/v1", 900_000, 604_800_000);
        Map<String, ResponseCookie> cookies = cookieManager.createAuthCookies(
                        new AuthResponse("access-token", "refresh-token", "student@example.com", "STUDENT", false),
                        false)
                .stream()
                .collect(Collectors.toMap(ResponseCookie::getName, Function.identity()));

        assertTrue(cookies.get(AuthCookieManager.ACCESS_COOKIE).isHttpOnly());
        assertTrue(cookies.get(AuthCookieManager.REFRESH_COOKIE).isHttpOnly());
        assertFalse(cookies.get(AuthCookieManager.ROLE_COOKIE).isHttpOnly());
        assertEquals("/api/v1", cookies.get(AuthCookieManager.ACCESS_COOKIE).getPath());
        assertEquals("STUDENT", cookies.get(AuthCookieManager.ROLE_COOKIE).getValue());
        assertEquals("Lax", cookies.get(AuthCookieManager.REFRESH_COOKIE).getSameSite());
    }
}
