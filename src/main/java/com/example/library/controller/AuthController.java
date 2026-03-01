package com.example.library.controller;

import com.example.library.dto.request.LoginRequest;
import com.example.library.dto.response.AuthResponse;
import com.example.library.dto.request.UserRegistrationRequest; // Assuming you have this DTO for registration
import com.example.library.model.User;
import com.example.library.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/lms/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        // Input validation is handled by @Valid. If it fails, a 400 response is sent by global exception handler.

        // Perform authentication using the email as the principal and plain-text password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        // If authentication is successful, set it in the SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Retrieve UserDetails to get more info about the authenticated user
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Fetch your User model to get isAdmin status and original username
        Optional<User> userOptional = userRepository.findByEmail(userDetails.getUsername()); // userDetails.getUsername() holds the email

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // In a real application, you'd generate a JWT here.
            String mockToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"; // Placeholder

            AuthResponse authResponse = new AuthResponse(mockToken, user.getUsername(), user.getIsAdmin());
            return ResponseEntity.ok(authResponse);
        } else {
            // This case should ideally not happen if authentication was successful
            return new ResponseEntity<>("User details not found after successful authentication (internal error).", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Optional: A basic registration endpoint (assuming UserRegistrationDto exists)
    // You should create UserRegistrationDto if you don't have it.
    // Ensure this DTO has fields like username, email, and password.
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationRequest registrationDto) {
        if (userRepository.findByUsername(registrationDto.getUsername()).isPresent() ||
                userRepository.findByEmail(registrationDto.getEmail()).isPresent()) {
            return new ResponseEntity<>("Username or Email already taken!", HttpStatus.BAD_REQUEST);
        }

        User newUser = new User();
        newUser.setUsername(registrationDto.getUsername());
        newUser.setEmail(registrationDto.getEmail());
        newUser.setPasswordHash(passwordEncoder.encode(registrationDto.getPassword())); // Use passwordHash
        newUser.setFirstName("New");
        newUser.setLastName("User");
        newUser.setMemberSince(LocalDate.now());
        newUser.setIsAdmin(false);
        newUser.setIsActive(true);

        userRepository.save(newUser);
        return new ResponseEntity<>("User registered successfully!", HttpStatus.CREATED);
    }
}