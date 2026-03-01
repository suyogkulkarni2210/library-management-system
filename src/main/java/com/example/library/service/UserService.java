package com.example.library.service;

import com.example.library.dto.request.UserRegistrationRequest;
import com.example.library.dto.request.UserUpdateRequest;
import com.example.library.dto.response.UserResponse;
import com.example.library.exception.DuplicateEntryException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.User;
import com.example.library.model.BorrowingRecord;
import com.example.library.model.Fine;
import com.example.library.repository.BorrowingRecordRepository;
import com.example.library.repository.FineRepository;
import com.example.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;
    private final FineRepository fineRepository;

    @Autowired
    public UserService(UserRepository userRepository,  BorrowingRecordRepository borrowingRecordRepository,
                       FineRepository fineRepository) {
        this.userRepository = userRepository;
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToUserResponse);
    }

    @Transactional
    public UserResponse createUser(UserRegistrationRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateEntryException("Username '" + request.getUsername() + "' is already taken.");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateEntryException("Email '" + request.getEmail() + "' is already registered.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(request.getPassword());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setMemberSince(LocalDate.now());
        user.setIsActive(true);
        user.setIsAdmin(false);

        User savedUser = userRepository.save(user);

        return convertToUserResponse(savedUser);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest userDetailsRequest) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!existingUser.getUsername().equals(userDetailsRequest.getUsername()) &&
                userRepository.findByUsername(userDetailsRequest.getUsername()).isPresent()) {
            throw new DuplicateEntryException("Username '" + userDetailsRequest.getUsername() + "' is already taken.");
        }
        if (!existingUser.getEmail().equals(userDetailsRequest.getEmail()) &&
                userRepository.findByEmail(userDetailsRequest.getEmail()).isPresent()) {
            throw new DuplicateEntryException("Email '" + userDetailsRequest.getEmail() + "' is already registered by another user.");
        }

        existingUser.setUsername(userDetailsRequest.getUsername());
        existingUser.setEmail(userDetailsRequest.getEmail());
        existingUser.setFirstName(userDetailsRequest.getFirstName());
        existingUser.setLastName(userDetailsRequest.getLastName());
        existingUser.setIsActive(userDetailsRequest.getIsActive());
        existingUser.setIsAdmin(userDetailsRequest.getIsAdmin());

        User updatedUser = userRepository.save(existingUser);
        return convertToUserResponse(updatedUser); // Converts updated User to UserResponse
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        List<BorrowingRecord> activeLoans = borrowingRecordRepository.findByUserAndIsActiveLoanTrue(user);
        if (!activeLoans.isEmpty()) {
            throw new IllegalStateException("User with ID " + id + " has active loans and cannot be deleted.");
        }

        List<Fine> unpaidFines = fineRepository.findByUserAndStatus(user, "UNPAID");
        if (!unpaidFines.isEmpty()) {
            throw new IllegalStateException("User with ID " + id + " has unpaid fines and cannot be deleted.");
        }

        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::convertToUserResponse);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::convertToUserResponse);
    }

    private UserResponse convertToUserResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setMemberSince(user.getMemberSince());
        dto.setIsAdmin(user.getIsAdmin());
        dto.setIsActive(user.getIsActive());
        // Do NOT include passwordHash in the DTO
        return dto;
    }
}
