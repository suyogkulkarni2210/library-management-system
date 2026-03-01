package com.example.library.controller;

import com.example.library.dto.response.BookResponse; // NEW: Import BookResponse DTO
import com.example.library.dto.request.BookCreateRequest; // NEW: For creating books with DTOs
import com.example.library.dto.request.BookUpdateRequest; // NEW: For updating books with DTOs
import com.example.library.service.BookService;
import jakarta.validation.Valid; // NEW: For validating incoming DTOs
import org.springframework.data.domain.Page; // NEW: Import Spring's Page interface
import org.springframework.data.domain.Pageable; // NEW: Import Spring's Pageable interface
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional; // Keep Optional for single resource lookups

@RestController
@RequestMapping("/lms/books") // Base path for all endpoints in this controller
public class BookController {

    private final BookService bookService; // Dependency on BookService

    /**
     * Constructor-based dependency injection.
     * @param bookService The service responsible for book business logic.
     */
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Retrieves all books with pagination.
     * GET /api/books?page=0&size=10&sort=title,asc
     * @param pageable Pagination and sorting information provided by Spring Data.
     * @return A ResponseEntity containing a Page of BookResponse DTOs and HTTP status 200 OK.
     */
    @GetMapping
    public ResponseEntity<Page<BookResponse>> getAllBooks(Pageable pageable) {
        // Service now returns Page<BookResponse> directly
        Page<BookResponse> booksPage = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(booksPage);
    }

    /**
     * Retrieves a single book by its ID and returns it as a BookResponse DTO.
     * GET /api/books/{id}
     * @param id The ID of the book to retrieve.
     * @return A ResponseEntity containing the BookResponse DTO and 200 OK, or 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id) {
        // Service now returns Optional<BookResponse>
        Optional<BookResponse> book = bookService.getBookById(id);
        return book.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Finds books by their title with pagination.
     * GET /api/books/search/title?query=some_title&page=0&size=10
     * @param query The title (or part of it) to search for.
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of BookResponse DTOs and 200 OK.
     */
    @GetMapping("/search/title")
    public ResponseEntity<Page<BookResponse>> getBooksByTitle(@RequestParam("query") String query, Pageable pageable) {
        // Service now returns Page<BookResponse>
        Page<BookResponse> booksPage = bookService.getBooksByTitle(query, pageable);
        return ResponseEntity.ok(booksPage);
    }

    /**
     * Finds books by their author with pagination.
     * GET /api/books/search/author?query=some_author&page=0&size=10
     * @param query The author (or part of it) to search for.
     * @param pageable Pagination and sorting information.
     * @return A ResponseEntity containing a Page of BookResponse DTOs and 200 OK.
     */
    @GetMapping("/search/author")
    public ResponseEntity<Page<BookResponse>> getBooksByAuthor(@RequestParam("query") String query, Pageable pageable) {
        // Service now returns Page<BookResponse>
        Page<BookResponse> booksPage = bookService.getBooksByAuthor(query, pageable);
        return ResponseEntity.ok(booksPage);
    }

    /**
     * Finds a book by its ISBN and returns it as a BookResponse DTO.
     * GET /api/books/search/isbn?query=some_isbn
     * @param query The ISBN to search for.
     * @return A ResponseEntity containing the BookResponse DTO and 200 OK, or 404 Not Found.
     */
    @GetMapping("/search/isbn")
    public ResponseEntity<BookResponse> getBookByIsbn(@RequestParam("query") String query) {
        // Service now returns Optional<BookResponse>
        Optional<BookResponse> book = bookService.getBookByIsbn(query);
        return book.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Creates a new book using a BookCreateRequest DTO.
     * POST /api/books
     * @param request The BookCreateRequest DTO containing book details.
     * @return A ResponseEntity containing the created BookResponse DTO and 201 Created.
     * Business logic exceptions (e.g., DuplicateEntryException, ResourceNotFoundException for genres)
     * are now handled by GlobalExceptionHandler.
     */
    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookCreateRequest request) {
        // The @Valid annotation triggers validation on the incoming request DTO.
        // Service expects BookCreateRequest and returns BookResponse.
        BookResponse createdBook = bookService.addBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
    }

    /**
     * Updates an existing book using a BookUpdateRequest DTO.
     * PUT /api/books/{id}
     * @param id The ID of the book to update.
     * @param request The BookUpdateRequest DTO with updated details.
     * @return A ResponseEntity containing the updated BookResponse DTO and 200 OK.
     * Business logic exceptions (e.g., ResourceNotFoundException, DuplicateEntryException)
     * are now handled by GlobalExceptionHandler.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(@PathVariable Long id, @Valid @RequestBody BookUpdateRequest request) {
        // Service expects BookUpdateRequest and returns BookResponse.
        BookResponse updatedBook = bookService.updateBook(id, request);
        return ResponseEntity.ok(updatedBook);
    }

    /**
     * Deletes a book by its ID.
     * DELETE /api/books/{id}
     * @param id The ID of the book to delete.
     * @return A ResponseEntity with 204 No Content.
     * Business logic exceptions (e.g., ResourceNotFoundException, IllegalStateException)
     * are handled by GlobalExceptionHandler.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return ResponseEntity.noContent().build();
    }
}
