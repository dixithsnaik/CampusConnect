package com.campusconnect.controller.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campusconnect.dto.auth.RegisterRequest;
import com.campusconnect.service.auth.AuthService;


@RestController 
@RequestMapping ("auth")
public class AuthController {
    private final AuthService authService;
    
    public AuthController(AuthService authService){
        this.authService =authService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterRequest request) {
       authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }
    
}
