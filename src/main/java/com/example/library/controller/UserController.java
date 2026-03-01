package com.example.library.controller;

import com.example.library.dto.request.UserRegistrationRequest; // Import the Request DTO for creation
import com.example.library.dto.request.UserUpdateRequest; // Import the Request DTO for updates
import com.example.library.dto.response.UserResponse;// Import the Response DTO
import com.example.library.service.UserService;
import jakarta.validation.Valid; // IMPORTANT: For triggering validation annotations on DTOs
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/lms/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        Optional<UserResponse> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRegistrationRequest request) {
        UserResponse createdUser = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest userDetailsRequest) {

        UserResponse updatedUser = userService.updateUser(id, userDetailsRequest);
        return ResponseEntity.ok(updatedUser);

    }

    @DeleteMapping("/{id}") // Maps HTTP DELETE requests to /api/users/{id}
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build(); // Returns 204 No Content for successful deletion

    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationRequest userDto, BindingResult bindingResult) {
        // 1. Check if there are any validation errors
        if (bindingResult.hasErrors()) {
            // 2. If errors exist, collect them into a map for a structured response
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            // 3. Return a 400 Bad Request status with the error details
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>("User registered successfully!", HttpStatus.CREATED);

    }
}
