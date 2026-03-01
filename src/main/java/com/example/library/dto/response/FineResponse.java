package com.example.library.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
@NoArgsConstructor // Generates a no-argument constructor
@AllArgsConstructor // Generates a constructor with all fields
public class FineResponse {
    private Long id;
    private UserResponse user; // This MUST be UserResponse, NOT User!
    private Long borrowingRecordId; // Include BorrowingRecord ID, or a simplified DTO if more details needed
    private BigDecimal amount;
    private LocalDate fineDate;
    private LocalDate paidDate; // Will be null if unpaid
    private String status; // e.g., "UNPAID", "PAID"
}
