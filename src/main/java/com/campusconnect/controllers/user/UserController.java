package com.campusconnect.controllers.user;
import com.campusconnect.dto.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
       @RequestBody RegisterRequest request
    ) {
        // Implement user registration logic here
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(
       @RequestBody RegisterRequest request
    ) {
        // Implement user login logic here
        return ResponseEntity.ok("User logged in successfully");
    }
    @GetMapping("/profile")
    public ResponseEntity<String> getUserProfile() {
        // Implement logic to retrieve user profile here
        return ResponseEntity.ok("User profile data");
    }
}   
