package com.campusconnect.controllers.user;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campusconnect.dto.LoginRequest;
import com.campusconnect.dto.RegisterRequest;

@RestController
@RequestMapping("${api.prefix}/user")
public class UserController {

    @GetMapping("/profile")
    public ResponseEntity<String> getUserProfile() {
        // Implement logic to retrieve user profile here
        return ResponseEntity.ok("User profile data");
    }
}   
