package com.example.library.dto.response;

import lombok.Data;
import java.time.LocalDate;

/**
 * DTO for sending BorrowingRecord data as a response to the client.
 * Excludes direct references to User and Book entities to prevent circular dependencies
 * and LazyInitializationException, instead exposing only their IDs.
 */
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class BorrowingRecordResponse {
    private Long id;
    private Long userId; // Expose user ID
    private Long bookId; // Expose book ID
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private LocalDate dueDate;
    private String status; // e.g., "BORROWED", "RETURNED", "OVERDUE"
}
