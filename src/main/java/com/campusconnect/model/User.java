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
    private long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column (nullable = false, unique = true)
    private String phoneNumber;
    
    @Column (nullable = false)
    private String passwordHash;
    
    @Column(name = "identity_type", nullable = false)
    private String identityType;

    @Column(name = "institutional_id", nullable = false)
    private String institutionalId;

    @Column(name = "resume_url")
    private String resumeUrl;
}
