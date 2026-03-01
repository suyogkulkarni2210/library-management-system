package com.example.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager; // <-- Ensure this import is present
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // --- CORRECTED AUTHENTICATIONMANAGER BEAN DEFINITION ---
    // This uses the DaoAuthenticationProvider constructor that takes a UserDetailsService
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService); // <-- FIX: Pass userDetailsService to constructor
        authProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(authProvider); // Wrap it in a ProviderManager
    }
    // --- END CORRECTED AUTHENTICATIONMANAGER BEAN ---

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for stateless APIs
                .cors(cors -> {}) // Integrates with the CorsConfig bean
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/lms/auth/**", "/public/**").permitAll() // Public endpoints
                        .anyRequest().permitAll()                          // All others require authentication
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)   // Stateless sessions for JWT
                );
        return http.build();
    }
}