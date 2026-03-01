package com.example.library.service;

import com.example.library.model.Fine;
import com.example.library.model.BorrowingRecord; // Needed for fine calculation logic
import com.example.library.model.User; // Needed for fetching user
import com.example.library.repository.FineRepository;
import com.example.library.repository.UserRepository; // Dependency to fetch users
import com.example.library.repository.BorrowingRecordRepository; // Optional: If fine service directly creates borrowing records
import com.example.library.dto.response.FineResponse; // NEW: Import FineResponse DTO
import com.example.library.dto.response.UserResponse; // NEW: Import UserResponse DTO for nested mapping
// You might also need BorrowingRecordResponse if you want to expose more details than just ID

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; // NEW: For stream operations

@Service // Marks this class as a Spring Service component.
public class FineService {

    private final FineRepository fineRepository;
    private final UserRepository userRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;

    private static final BigDecimal DAILY_FINE_RATE = new BigDecimal("0.50"); // Example: $0.50 per day

    public FineService(FineRepository fineRepository, UserRepository userRepository,
                       BorrowingRecordRepository borrowingRecordRepository) {
        this.fineRepository = fineRepository;
        this.userRepository = userRepository;
        this.borrowingRecordRepository = borrowingRecordRepository;
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getAllFines() {
        return fineRepository.findAll().stream()
                .map(this::convertToFineResponse) // Convert each Fine entity to FineResponse DTO
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<FineResponse> getFineById(Long id) {
        return fineRepository.findById(id)
                .map(this::convertToFineResponse); // Convert Fine entity to FineResponse DTO if present
    }

    @Transactional
    public FineResponse createFine(BorrowingRecord borrowingRecord) {
        // Business Rule 1: Ensure the borrowing record has a return date and is overdue.
        if (borrowingRecord.getReturnDate() == null || borrowingRecord.getReturnDate().isBefore(borrowingRecord.getDueDate())) {
            throw new IllegalArgumentException("Borrowing record is not overdue or return date is missing for fine calculation.");
        }

        // Business Rule 2: Calculate the number of overdue days.
        long overdueDays = ChronoUnit.DAYS.between(borrowingRecord.getDueDate(), borrowingRecord.getReturnDate());
        if (overdueDays <= 0) {
            throw new IllegalArgumentException("Book was not overdue, no fine applies.");
        }

        // Business Rule 3: Calculate the fine amount.
        BigDecimal fineAmount = DAILY_FINE_RATE.multiply(new BigDecimal(overdueDays));

        // Business Rule 4: Create the new fine record.
        Fine newFine = new Fine();
        newFine.setUser(borrowingRecord.getUser());
        newFine.setBorrowingRecord(borrowingRecord);
        newFine.setAmount(fineAmount);
        newFine.setFineDate(LocalDate.now());
        newFine.setStatus("UNPAID"); // Set status to UNPAID for new fines
        newFine.setPaidDate(null); // Explicitly null for new unpaid fines

        Fine savedFine = fineRepository.save(newFine);
        return convertToFineResponse(savedFine); // Convert to DTO and return
    }

    @Transactional
    public FineResponse markFineAsPaid(Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new IllegalArgumentException("Fine not found with ID: " + fineId));

        // Business Rule: Only unpaid fines can be marked as paid.
        if ("PAID".equalsIgnoreCase(fine.getStatus())) {
            throw new IllegalStateException("Fine with ID " + fineId + " is already marked as paid.");
        }

        fine.setStatus("PAID"); // Update status to PAID
        fine.setPaidDate(LocalDate.now()); // Set the paidDate

        Fine updatedFine = fineRepository.save(fine);
        return convertToFineResponse(updatedFine); // Convert to DTO and return
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getFinesByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return fineRepository.findByUser(user).stream()
                .map(this::convertToFineResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getUnpaidFinesByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return fineRepository.findByUserAndStatus(user, "UNPAID").stream()
                .map(this::convertToFineResponse)
                .collect(Collectors.toList());
    }

    private FineResponse convertToFineResponse(Fine fine) {
        FineResponse dto = new FineResponse();
        dto.setId(fine.getId());
        dto.setAmount(fine.getAmount());
        dto.setFineDate(fine.getFineDate());
        dto.setPaidDate(fine.getPaidDate());
        dto.setStatus(fine.getStatus());


        if (fine.getUser() != null) {
            UserResponse userDto = new UserResponse();
            userDto.setId(fine.getUser().getId());
            userDto.setUsername(fine.getUser().getUsername());
            userDto.setEmail(fine.getUser().getEmail());
            userDto.setFirstName(fine.getUser().getFirstName());
            userDto.setLastName(fine.getUser().getLastName());
            userDto.setMemberSince(fine.getUser().getMemberSince());
            userDto.setIsAdmin(fine.getUser().getIsAdmin());
            userDto.setIsActive(fine.getUser().getIsActive());
            dto.setUser(userDto);
        }

        // Map BorrowingRecord ID directly (or convert to a DTO if more details are needed)
        if (fine.getBorrowingRecord() != null) {
            dto.setBorrowingRecordId(fine.getBorrowingRecord().getId());
        }
        return dto;
    }
}
