package com.campusconnect.repositories.auth;

import org.springframework.http.ResponseEntity;

import com.campusconnect.dto.request.auth.RegisterRequest;

public class AuthRepository {
    public ResponseEntity<String> registerUser(RegisterRequest request) {
        // Implement the logic to save the user to the database
        return ResponseEntity.ok("User registered successfully");
    }
}
