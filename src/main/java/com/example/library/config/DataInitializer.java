package com.example.library.config;

import com.example.library.model.User;
import com.example.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder; // Needed for hashing passwords

import java.time.LocalDate;
import java.util.Optional;

@Configuration
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            System.out.println("--- DataInitializer: Starting initial user data check ---");

            // Example User
            Optional<User> userOptional = userRepository.findByEmail("user@example.com"); // Use email to check existence
            if (userOptional.isEmpty()) {
                User user = new User();
                user.setUsername("regularuser"); // A distinct username for display
                user.setEmail("user@example.com"); // Login email
                user.setPasswordHash(passwordEncoder.encode("password")); // HASH THE PASSWORD
                user.setFirstName("Regular");
                user.setLastName("User");
                user.setMemberSince(LocalDate.now());
                user.setIsAdmin(false);
                user.setIsActive(true);
                userRepository.save(user);
                System.out.println("DataInitializer: Successfully created default 'user' account.");
            } else {
                System.out.println("DataInitializer: Default 'user' account already exists. Skipping creation.");
            }

            // Example Admin User
            Optional<User> adminOptional = userRepository.findByEmail("admin@example.com"); // Use email to check existence
            if (adminOptional.isEmpty()) {
                User admin = new User();
                admin.setUsername("adminuser"); // A distinct username for display
                admin.setEmail("admin@example.com"); // Login email
                admin.setPasswordHash(passwordEncoder.encode("adminpass")); // HASH THE PASSWORD
                admin.setFirstName("Administrator");
                admin.setLastName("User");
                admin.setMemberSince(LocalDate.now());
                admin.setIsAdmin(true);
                admin.setIsActive(true);
                userRepository.save(admin);
                System.out.println("DataInitializer: Successfully created default 'admin' account.");
            } else {
                System.out.println("DataInitializer: Default 'admin' account already exists. Skipping creation.");
            }

            System.out.println("--- DataInitializer: Initial user data check complete ---");
        };
    }
}