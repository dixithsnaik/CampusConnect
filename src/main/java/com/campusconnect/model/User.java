package com.campusconnect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity 
@Table(name ="users")
@Getter
@Setter
@Builder 
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(length = 150)
    private String department;

    @Column(length = 150)
    private String designation;

    @Builder.Default
    @Column(name = "details_submitted", nullable = false)
    private boolean detailsSubmitted = false;

    @Column(name = "profile_picture_url", length = 2048)
    private String profilePictureUrl;
}
