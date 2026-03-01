package com.example.library.controller;

import com.example.library.dto.request.ReservationCreateRequest; // Ensure this DTO exists or is defined internally
import com.example.library.dto.response.ReservationResponse; // NEW: Import ReservationResponse DTO
import com.example.library.service.ReservationService;
import org.springframework.data.domain.Page; // NEW: Import Spring's Page interface
import org.springframework.data.domain.Pageable; // NEW: Import Spring's Pageable interface
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST Controller for managing Reservation resources.
 * Handles incoming HTTP requests and delegates business logic to the ReservationService.
 * Provides endpoints for creating, cancelling, and querying reservations.
 * Now supports pagination and uses DTOs for responses.
 */
@RestController // Marks this class as a REST Controller
@RequestMapping("/api/reservations") // Base path for all endpoints in this controller
public class ReservationController {

    private final ReservationService reservationService; // Dependency on ReservationService

    /**
     * Constructor-based dependency injection.
     * @param reservationService The service responsible for reservation business logic.
     */
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Retrieves all reservations with pagination.
     * GET /api/reservations?page=0&size=10&sort=reservationDate,desc
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of ReservationResponse DTOs and HTTP status 200 OK.
     */
    @GetMapping
    public ResponseEntity<Page<ReservationResponse>> getAllReservations(Pageable pageable) {
        Page<ReservationResponse> reservationsPage = reservationService.getAllReservations(pageable);
        return ResponseEntity.ok(reservationsPage);
    }

    /**
     * Retrieves a single reservation by its ID.
     * GET /api/reservations/{id}
     * @param id The ID of the reservation to retrieve.
     * @return A ResponseEntity containing the ReservationResponse DTO and 200 OK, or 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        Optional<ReservationResponse> reservation = reservationService.getReservationById(id);
        return reservation.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Creates a new book reservation for a user.
     * POST /api/reservations/create
     * @param request A DTO containing "userId" and "bookId".
     * @return A ResponseEntity containing the created ReservationResponse DTO and 201 Created.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @PostMapping("/create")
    public ResponseEntity<ReservationResponse> createReservation(@RequestBody CreateReservationRequest request) {
        ReservationResponse newReservation = reservationService.createReservation(request.getUserId(), request.getBookId());
        return ResponseEntity.status(HttpStatus.CREATED).body(newReservation);
    }

    /**
     * Cancels an existing reservation.
     * POST /api/reservations/cancel/{reservationId}
     * @param reservationId The ID of the reservation to cancel.
     * @return A ResponseEntity containing the updated (cancelled) ReservationResponse DTO and 200 OK.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @PostMapping("/cancel/{reservationId}")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long reservationId) {
        ReservationResponse cancelledReservation = reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok(cancelledReservation);
    }

    /**
     * Retrieves all active reservations for a specific user with pagination.
     * GET /api/reservations/user/{userId}/active?page=0&size=10
     * @param userId The ID of the user.
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of active ReservationResponse DTOs and 200 OK.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<Page<ReservationResponse>> getActiveReservationsByUser(@PathVariable Long userId, Pageable pageable) {
        Page<ReservationResponse> reservationsPage = reservationService.getActiveReservationsByUser(userId, pageable);
        return ResponseEntity.ok(reservationsPage);
    }

    /**
     * Retrieves all active reservations for a specific book with pagination.
     * GET /api/reservations/book/{bookId}/active?page=0&size=10
     * @param bookId The ID of the book.
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of active ReservationResponse DTOs and 200 OK.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @GetMapping("/book/{bookId}/active")
    public ResponseEntity<Page<ReservationResponse>> getActiveReservationsByBook(@PathVariable Long bookId, Pageable pageable) {
        Page<ReservationResponse> reservationsPage = reservationService.getActiveReservationsByBook(bookId, pageable);
        return ResponseEntity.ok(reservationsPage);
    }

    /**
     * Simple DTO for creating reservation requests.
     * This class is used to map the JSON request body for create reservation operations.
     * Ideally, this would be in its own file: `com.example.library.dto.request.CreateReservationRequest`.
     */
    static class CreateReservationRequest {
        private Long userId;
        private Long bookId;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getBookId() {
            return bookId;
        }

        public void setBookId(Long bookId) {
            this.bookId = bookId;
        }
    }
}
