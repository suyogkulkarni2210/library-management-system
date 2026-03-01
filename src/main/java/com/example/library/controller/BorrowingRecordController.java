package com.example.library.controller;

import com.example.library.dto.response.BorrowingRecordResponse; // NEW: Import BorrowingRecordResponse DTO
import com.example.library.service.BorrowingRecordService;
import org.springframework.data.domain.Page; // NEW: Import Spring's Page interface
import org.springframework.data.domain.Pageable; // NEW: Import Spring's Pageable interface
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST Controller for managing BorrowingRecord resources.
 * Handles incoming HTTP requests and delegates business logic to the BorrowingRecordService.
 * Provides endpoints for borrowing, returning, and querying borrowing records.
 * Now supports pagination and uses DTOs for responses.
 */
@RestController // Marks this class as a REST Controller
@RequestMapping("/api/borrowings") // Base path for all endpoints in this controller
public class BorrowingRecordController {

    private final BorrowingRecordService borrowingRecordService; // Dependency on BorrowingRecordService

    /**
     * Constructor-based dependency injection.
     * @param borrowingRecordService The service responsible for borrowing record business logic.
     */
    public BorrowingRecordController(BorrowingRecordService borrowingRecordService) {
        this.borrowingRecordService = borrowingRecordService;
    }

    /**
     * Retrieves all borrowing records with pagination.
     * GET /api/borrowings?page=0&size=10&sort=borrowDate,desc
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of BorrowingRecordResponse DTOs and HTTP status 200 OK.
     */
    @GetMapping
    public ResponseEntity<Page<BorrowingRecordResponse>> getAllBorrowingRecords(Pageable pageable) {
        Page<BorrowingRecordResponse> recordsPage = borrowingRecordService.getAllBorrowingRecords(pageable);
        return ResponseEntity.ok(recordsPage);
    }

    /**
     * Retrieves a single borrowing record by its ID.
     * GET /api/borrowings/{id}
     * @param id The ID of the borrowing record to retrieve.
     * @return A ResponseEntity containing the BorrowingRecordResponse DTO and 200 OK, or 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BorrowingRecordResponse> getBorrowingRecordById(@PathVariable Long id) {
        Optional<BorrowingRecordResponse> record = borrowingRecordService.getBorrowingRecordById(id);
        return record.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Processes the borrowing of a book.
     * POST /api/borrowings/borrow
     * @param request A DTO containing "userId" and "bookId".
     * @return A ResponseEntity containing the created BorrowingRecordResponse DTO and 201 Created.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @PostMapping("/borrow")
    public ResponseEntity<BorrowingRecordResponse> borrowBook(@RequestBody BorrowReturnRequest request) {
        BorrowingRecordResponse newRecord = borrowingRecordService.borrowBook(request.getUserId(), request.getBookId());
        return ResponseEntity.status(HttpStatus.CREATED).body(newRecord);
    }

    /**
     * Processes the return of a book.
     * POST /api/borrowings/return/{recordId}
     * @param recordId The ID of the borrowing record to update.
     * @return A ResponseEntity containing the updated (returned) BorrowingRecordResponse DTO and 200 OK.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @PostMapping("/return/{recordId}")
    public ResponseEntity<BorrowingRecordResponse> returnBook(@PathVariable Long recordId) {
        BorrowingRecordResponse returnedRecord = borrowingRecordService.returnBook(recordId);
        return ResponseEntity.ok(returnedRecord);
    }

    /**
     * Retrieves all active (BORROWED) borrowing records for a specific user with pagination.
     * GET /api/borrowings/user/{userId}/active?page=0&size=10
     * @param userId The ID of the user.
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of active BorrowingRecordResponse DTOs and 200 OK.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<Page<BorrowingRecordResponse>> getActiveBorrowingRecordsByUser(@PathVariable Long userId, Pageable pageable) {
        Page<BorrowingRecordResponse> recordsPage = borrowingRecordService.getActiveBorrowingRecordsByUser(userId, pageable);
        return ResponseEntity.ok(recordsPage);
    }

    /**
     * Retrieves all active (BORROWED) borrowing records for a specific book with pagination.
     * GET /api/borrowings/book/{bookId}/active?page=0&size=10
     * @param bookId The ID of the book.
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of active BorrowingRecordResponse DTOs and 200 OK.
     * Exceptions are handled by GlobalExceptionHandler.
     */
    @GetMapping("/book/{bookId}/active")
    public ResponseEntity<Page<BorrowingRecordResponse>> getActiveBorrowingRecordsByBook(@PathVariable Long bookId, Pageable pageable) {
        Page<BorrowingRecordResponse> recordsPage = borrowingRecordService.getActiveBorrowingRecordsByBook(bookId, pageable);
        return ResponseEntity.ok(recordsPage);
    }

    /**
     * Simple DTO for borrowing and returning requests.
     * This class is used to map the JSON request body for borrow book operations.
     * Ideally, this would be in its own file: `com.example.library.dto.request.BorrowReturnRequest`.
     */
    static class BorrowReturnRequest {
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
