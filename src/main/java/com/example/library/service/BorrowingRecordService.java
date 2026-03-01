package com.example.library.service;

import com.example.library.dto.response.BorrowingRecordResponse;
import com.example.library.exception.BookUnavailableException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.model.BorrowingRecord;
import com.example.library.model.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowingRecordRepository;
import com.example.library.repository.UserRepository;
import org.springframework.data.domain.Page; // NEW: Import Spring's Page interface
import org.springframework.data.domain.Pageable; // NEW: Import Spring's Pageable interface
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for managing BorrowingRecord-related business logic.
 * This class orchestrates data access via the BorrowingRecordRepository
 * and applies business rules for borrowing and returning books.
 * Now supports pagination and uses DTOs for responses.
 */
@Service
public class BorrowingRecordService {

    private final BorrowingRecordRepository borrowingRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BorrowingRecordService(
            BorrowingRecordRepository borrowingRecordRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves all borrowing records with pagination and converts them into BorrowingRecordResponse DTOs.
     * @param pageable Pagination and sorting information.
     * @return A Page of BorrowingRecordResponse DTOs.
     */
    @Transactional(readOnly = true)
    public Page<BorrowingRecordResponse> getAllBorrowingRecords(Pageable pageable) {
        return borrowingRecordRepository.findAll(pageable)
                .map(this::convertToBorrowingRecordResponse);
    }

    /**
     * Retrieves a single borrowing record by its unique ID and converts it to a BorrowingRecordResponse DTO.
     * @param id The ID of the borrowing record to find.
     * @return An Optional containing the BorrowingRecordResponse DTO if found, otherwise an empty Optional.
     */
    @Transactional(readOnly = true)
    public Optional<BorrowingRecordResponse> getBorrowingRecordById(Long id) {
        return borrowingRecordRepository.findById(id)
                .map(this::convertToBorrowingRecordResponse);
    }

    /**
     * Processes the borrowing of a book by a user.
     * Decrements available copies and creates a new borrowing record.
     * @param userId The ID of the user.
     * @param bookId The ID of the book.
     * @return The created BorrowingRecordResponse DTO.
     * @throws ResourceNotFoundException if user or book not found.
     * @throws BookUnavailableException if no copies are available for borrowing.
     * @throws IllegalStateException if the user already has an active borrow for this book.
     */
    @Transactional
    public BorrowingRecordResponse borrowBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

        // Check if the user already has an active borrowing record for this book
        if (borrowingRecordRepository.findByUserAndBookAndStatus(user, book, "BORROWED").isPresent()) {
            throw new IllegalStateException("User '" + user.getUsername() + "' already has this book '" + book.getTitle() + "' currently borrowed.");
        }

        if (book.getAvailableCopies() <= 0) {
            throw new BookUnavailableException("No copies of book '" + book.getTitle() + "' are currently available for borrowing.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book); // Update book's available copies

        BorrowingRecord newRecord = new BorrowingRecord();
        newRecord.setUser(user);
        newRecord.setBook(book);
        newRecord.setBorrowDate(LocalDate.now());
        newRecord.setStatus("BORROWED"); // Set initial status

        // FIX: Set a due date for the new borrowing record to resolve the database constraint violation.
        newRecord.setDueDate(LocalDate.now().plusDays(5));

        BorrowingRecord savedRecord = borrowingRecordRepository.save(newRecord);
        return convertToBorrowingRecordResponse(savedRecord);
    }

    /**
     * Processes the return of a book.
     * Increments available copies and updates the borrowing record status.
     * @param recordId The ID of the borrowing record to update.
     * @return The updated BorrowingRecordResponse DTO.
     * @throws ResourceNotFoundException if the borrowing record is not found.
     * @throws IllegalStateException if the book is not currently borrowed (status is not "BORROWED").
     */
    @Transactional
    public BorrowingRecordResponse returnBook(Long recordId) {
        BorrowingRecord record = borrowingRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing record not found with ID: " + recordId));

        if (!"BORROWED".equalsIgnoreCase(record.getStatus())) {
            throw new IllegalStateException("Book with record ID " + recordId + " is not currently borrowed.");
        }

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book); // Update book's available copies

        record.setReturnDate(LocalDate.now());
        record.setStatus("RETURNED"); // Update status

        BorrowingRecord updatedRecord = borrowingRecordRepository.save(record);
        return convertToBorrowingRecordResponse(updatedRecord);
    }

    /**
     * Retrieves all active (BORROWED) borrowing records for a specific user with pagination.
     * @param userId The ID of the user.
     * @param pageable Pagination and sorting information.
     * @return A Page of active BorrowingRecordResponse DTOs for the user.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @Transactional(readOnly = true)
    public Page<BorrowingRecordResponse> getActiveBorrowingRecordsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return borrowingRecordRepository.findByUserAndStatus(user, "BORROWED", pageable) // Ensure this method exists in repository
                .map(this::convertToBorrowingRecordResponse);
    }

    /**
     * Retrieves all active (BORROWED) borrowing records for a specific book with pagination.
     * @param bookId The ID of the book.
     * @param pageable Pagination and sorting information.
     * @return A Page of active BorrowingRecordResponse DTOs for the book.
     * @throws ResourceNotFoundException if the book is not found.
     */
    @Transactional(readOnly = true)
    public Page<BorrowingRecordResponse> getActiveBorrowingRecordsByBook(Long bookId, Pageable pageable) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));
        return borrowingRecordRepository.findByBookAndStatus(book, "BORROWED", pageable) // Ensure this method exists in repository
                .map(this::convertToBorrowingRecordResponse);
    }

    /**
     * Helper method to convert a BorrowingRecord entity to a BorrowingRecordResponse DTO.
     * @param record The BorrowingRecord entity to convert.
     * @return The corresponding BorrowingRecordResponse DTO.
     */
    private BorrowingRecordResponse convertToBorrowingRecordResponse(BorrowingRecord record) {
        BorrowingRecordResponse dto = new BorrowingRecordResponse();
        dto.setId(record.getId());
        dto.setUserId(record.getUser() != null ? record.getUser().getId() : null);
        dto.setBookId(record.getBook() != null ? record.getBook().getId() : null);
        dto.setBorrowDate(record.getBorrowDate());
        dto.setReturnDate(record.getReturnDate());
        dto.setDueDate(record.getDueDate());
        dto.setStatus(record.getStatus());
        return dto;
    }
}
