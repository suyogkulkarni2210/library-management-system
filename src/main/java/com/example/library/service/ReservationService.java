package com.example.library.service;

import com.example.library.dto.response.ReservationResponse; // NEW: Import ReservationResponse DTO
import com.example.library.model.Book;
import com.example.library.model.Reservation;
import com.example.library.model.User;
import com.example.library.repository.ReservationRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.UserRepository;
import com.example.library.exception.ResourceNotFoundException; // Import custom exception
import com.example.library.exception.BookUnavailableException; // Import custom exception
import org.springframework.data.domain.Page; // NEW: Import Spring's Page interface
import org.springframework.data.domain.Pageable; // NEW: Import Spring's Pageable interface
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; // For stream operations

/**
 * Service layer for managing Reservation-related business logic.
 * This class orchestrates data access via the ReservationRepository
 * and applies business rules for creating and cancelling book reservations.
 * Now supports pagination and uses DTOs for responses.
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all reservations with pagination and converts them into ReservationResponse DTOs.
     * @param pageable Pagination and sorting information.
     * @return A Page of ReservationResponse DTOs.
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponse> getAllReservations(Pageable pageable) {
        return reservationRepository.findAll(pageable)
                .map(this::convertToReservationResponse);
    }

    /**
     * Retrieves a single reservation by its unique ID and converts it to a ReservationResponse DTO.
     * @param id The ID of the reservation to find.
     * @return An Optional containing the ReservationResponse DTO if found, otherwise an empty Optional.
     */
    @Transactional(readOnly = true)
    public Optional<ReservationResponse> getReservationById(Long id) {
        return reservationRepository.findById(id)
                .map(this::convertToReservationResponse);
    }

    /**
     * Creates a new book reservation for a user.
     * @param userId The ID of the user making the reservation.
     * @param bookId The ID of the book to be reserved.
     * @return The created ReservationResponse DTO.
     * @throws ResourceNotFoundException if user or book not found.
     * @throws IllegalStateException if the user already has an active reservation for this book.
     */
    @Transactional
    public ReservationResponse createReservation(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

        // Check if user already has an active reservation for this book
        if (reservationRepository.findByUserAndBookAndStatus(user, book, "ACTIVE").isPresent()) {
            throw new IllegalStateException("User '" + user.getUsername() + "' already has an active reservation for book '" + book.getTitle() + "'.");
        }

        Reservation newReservation = new Reservation();
        newReservation.setUser(user);
        newReservation.setBook(book);
        newReservation.setReservationDate(LocalDate.now());
        newReservation.setStatus("ACTIVE"); // Set initial status
        newReservation.setIsActive(true); // Explicitly set isActive to true for new reservations

        Reservation savedReservation = reservationRepository.save(newReservation);
        return convertToReservationResponse(savedReservation);
    }

    /**
     * Cancels an existing reservation.
     * @param reservationId The ID of the reservation to cancel.
     * @return The updated ReservationResponse DTO.
     * @throws ResourceNotFoundException if the reservation is not found.
     * @throws IllegalStateException if the reservation is not active.
     */
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        if (!"ACTIVE".equalsIgnoreCase(reservation.getStatus())) {
            throw new IllegalStateException("Reservation with ID " + reservationId + " is not active and cannot be cancelled.");
        }

        reservation.setStatus("CANCELLED");
        reservation.setIsActive(false); // Explicitly set isActive to false when cancelled

        Reservation updatedReservation = reservationRepository.save(reservation);
        return convertToReservationResponse(updatedReservation);
    }

    /**
     * Retrieves all active reservations for a specific user with pagination.
     * @param userId The ID of the user.
     * @param pageable Pagination and sorting information.
     * @return A Page of active ReservationResponse DTOs for the user.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponse> getActiveReservationsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return reservationRepository.findByUserAndStatus(user, "ACTIVE", pageable) // Ensure this method exists in repository
                .map(this::convertToReservationResponse);
    }

    /**
     * Retrieves all active reservations for a specific book with pagination.
     * @param bookId The ID of the book.
     * @param pageable Pagination and sorting information.
     * @return A Page of active ReservationResponse DTOs for the book.
     * @throws ResourceNotFoundException if the book is not found.
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponse> getActiveReservationsByBook(Long bookId, Pageable pageable) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));
        return reservationRepository.findByBookAndStatus(book, "ACTIVE", pageable) // Ensure this method exists in repository
                .map(this::convertToReservationResponse);
    }

    /**
     * Helper method to convert a Reservation entity to a ReservationResponse DTO.
     * @param reservation The Reservation entity to convert.
     * @return The corresponding ReservationResponse DTO.
     */
    private ReservationResponse convertToReservationResponse(Reservation reservation) {
        ReservationResponse dto = new ReservationResponse();
        dto.setId(reservation.getId());
        dto.setUserId(reservation.getUser() != null ? reservation.getUser().getId() : null);
        dto.setBookId(reservation.getBook() != null ? reservation.getBook().getId() : null);
        dto.setReservationDate(reservation.getReservationDate());
        dto.setIsActive(reservation.getIsActive());
        dto.setStatus(reservation.getStatus());
        dto.setPickupDeadline(reservation.getPickupDeadline());
        return dto;
    }
}
