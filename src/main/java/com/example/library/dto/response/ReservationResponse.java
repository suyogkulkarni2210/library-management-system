package com.example.library.dto.response;

import lombok.Data;
import java.time.LocalDate;

/**
 * DTO for sending Reservation data as a response to the client.
 * Excludes direct references to User and Book entities to prevent circular dependencies
 * and LazyInitializationException, instead exposing only their IDs.
 */
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class ReservationResponse {
    private Long id;
    private Long userId; // Expose user ID
    private Long bookId; // Expose book ID
    private LocalDate reservationDate;
    private Boolean isActive;
    private String status;
    private LocalDate pickupDeadline;
}
