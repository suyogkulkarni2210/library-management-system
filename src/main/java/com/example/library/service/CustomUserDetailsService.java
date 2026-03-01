package com.example.library.service;

import com.example.library.model.User;
import com.example.library.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String emailOrUsername) throws UsernameNotFoundException {
        // IMPORTANT: We treat the incoming 'username' parameter as the user's email for login
        User user = userRepository.findByEmail(emailOrUsername) // Fetch by email
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + emailOrUsername));

        // Determine authorities (roles) based on isAdmin field
        List<GrantedAuthority> authorities;
        if (Boolean.TRUE.equals(user.getIsAdmin())) {
            authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else {
            authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        }

        // Return Spring Security's UserDetails object
        // Use user.getEmail() as the principal's username and user.getPasswordHash() for the password
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),         // Principal's username (Spring Security uses this, so we provide email)
                user.getPasswordHash(),  // The HASHED password from your User model
                user.getIsActive(),      // Account is enabled if isActive is true
                true,                    // Account is not expired
                true,                    // Credentials are not expired
                true,                    // Account is not locked
                authorities              // List of roles/authorities
        );
    }
}