package com.example.library.model;

import com.fasterxml.jackson.annotation.JsonIgnore; // Import for JSON serialization control
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Data // Lombok annotation for getters, setters, etc.
public class User { // NEW: Implements UserDetails

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT UNSIGNED")
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore // Ensures password is not serialized to JSON responses
    @Column(nullable = false)
    private String passwordHash; // Storing hashed password

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "member_since", nullable = false)
    private LocalDate memberSince;

    @Column(name = "is_admin", nullable = false)
    private Boolean isAdmin = false; // Default to false for new users

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true; // Default to true


}
