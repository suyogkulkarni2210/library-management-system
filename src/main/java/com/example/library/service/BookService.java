package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.BorrowingRecord;
import com.example.library.model.Genre;
import com.example.library.model.Reservation;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowingRecordRepository;
import com.example.library.repository.GenreRepository;
import com.example.library.dto.response.BookResponse; // NEW: Import BookResponse DTO
import com.example.library.dto.response.GenreResponse; // NEW: Import GenreResponse DTO for nested genres
import com.example.library.dto.request.BookCreateRequest; // NEW: Import for addBook method
import com.example.library.dto.request.BookUpdateRequest; // NEW: Import for updateBook method
import com.example.library.exception.DuplicateEntryException; // Use specific exceptions
import com.example.library.exception.ResourceNotFoundException; // Use specific exceptions
import com.example.library.repository.ReservationRepository;
import org.springframework.data.domain.Page; // Import Spring's Page interface
import org.springframework.data.domain.Pageable; // Import Spring's Pageable interface
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors; // For stream operations

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final GenreRepository genreRepository; // Dependency to manage Genre relationships
    // TODO: Add BorrowingRecordRepository and ReservationRepository for deleteBook business checks.
    private final BorrowingRecordRepository borrowingRecordRepository;
    private final ReservationRepository reservationRepository;


    public BookService(BookRepository bookRepository, GenreRepository genreRepository, BorrowingRecordRepository borrowingRecordRepository, ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::convertToBookResponse);
    }

    @Transactional(readOnly = true)
    public Optional<BookResponse> getBookById(Long id) {
        return bookRepository.findById(id).map(this::convertToBookResponse);
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> getBooksByTitle(String title, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(title, pageable)
                .map(this::convertToBookResponse);
    }
    @Transactional(readOnly = true)
    public Page<BookResponse> getBooksByAuthor(String author, Pageable pageable) {
        return bookRepository.findByAuthorContainingIgnoreCase(author, pageable)
                .map(this::convertToBookResponse);
    }

    @Transactional(readOnly = true)
    public Optional<BookResponse> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn).map(this::convertToBookResponse);
    }

    @Transactional
    public BookResponse addBook(BookCreateRequest request) {
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new DuplicateEntryException("Book with ISBN " + request.getIsbn() + " already exists.");
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublicationYear(request.getPublicationYear());
        book.setPublisher(request.getPublisher());
        book.setDescription(request.getDescription());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies());
        book.setImageUrl(request.getImageUrl());

        // Handle genres: Fetch managed Genre entities based on IDs from the request DTO
        Set<Genre> managedGenres = getManagedGenresFromIds(request.getGenreIds());
        book.setGenres(managedGenres);

        Book savedBook = bookRepository.save(book);
        return convertToBookResponse(savedBook); // Convert and return DTO
    }

    @Transactional
    public BookResponse updateBook(Long id, BookUpdateRequest request) { // Changed parameter to BookUpdateRequest
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        // Business Rule: Check for ISBN uniqueness if ISBN is being changed
        if (!existingBook.getIsbn().equals(request.getIsbn()) &&
                bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new DuplicateEntryException("Updated ISBN '" + request.getIsbn() + "' already exists for another book.");
        }

        existingBook.setTitle(request.getTitle());
        existingBook.setAuthor(request.getAuthor());
        existingBook.setIsbn(request.getIsbn());
        existingBook.setPublicationYear(request.getPublicationYear());
        existingBook.setPublisher(request.getPublisher());
        existingBook.setDescription(request.getDescription());
        existingBook.setTotalCopies(request.getTotalCopies());
        existingBook.setImageUrl(request.getImageUrl());
        existingBook.setAvailableCopies(request.getAvailableCopies()); // Allows direct update for inventory

        // Handle updating genres: Fetch managed Genre entities based on IDs from the request DTO
        Set<Genre> managedGenres = getManagedGenresFromIds(request.getGenreIds());
        existingBook.setGenres(managedGenres);

        Book updatedBook = bookRepository.save(existingBook);
        return convertToBookResponse(updatedBook); // Convert and return DTO
    }

    @Transactional
    public void deleteBookById(Long id) {
        Book bookToDelete = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        // Check for active borrowing records.
        // The repository method now returns a List, so you check if it's empty.
        List<BorrowingRecord> borrowingRecords = borrowingRecordRepository.findByBookAndStatus(bookToDelete, "BORROWED");
        if (!borrowingRecords.isEmpty()) {
            throw new IllegalStateException("Book with ID " + id + " has active loans and cannot be deleted.");
        }

        // Check for active reservations.
        // The repository method now returns a List, so you check if it's empty.
        List<Reservation> reservations = reservationRepository.findByBookAndStatus(bookToDelete, "ACTIVE");
        if (!reservations.isEmpty()) {
            throw new IllegalStateException("Book with ID " + id + " has active reservations and cannot be deleted.");
        }

        bookRepository.deleteById(id);
    }

    private BookResponse convertToBookResponse(Book book) {
        BookResponse dto = new BookResponse();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setPublicationYear(book.getPublicationYear());
        dto.setPublisher(book.getPublisher());
        dto.setDescription(book.getDescription());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setImageUrl(book.getImageUrl());
        dto.setAvailableCopies(book.getAvailableCopies());

        // Convert associated Genres to GenreResponse DTOs for the response
        if (book.getGenres() != null && !book.getGenres().isEmpty()) {
            Set<GenreResponse> genreResponses = book.getGenres().stream()
                    .map(this::convertToGenreResponse)
                    .collect(Collectors.toSet());
            dto.setGenres(genreResponses);
        } else {
            dto.setGenres(new HashSet<>()); // Ensure it's not null, send empty set
        }

        return dto;
    }

    private GenreResponse convertToGenreResponse(Genre genre) {
        GenreResponse genreDto = new GenreResponse();
        genreDto.setId(genre.getId());
        genreDto.setName(genre.getName());
        return genreDto;
    }

    private Set<Genre> getManagedGenresFromIds(Set<Long> genreIds) {
        Set<Genre> managedGenres = new HashSet<>();
        if (genreIds != null && !genreIds.isEmpty()) {
            for (Long genreId : genreIds) {
                genreRepository.findById(genreId)
                        .ifPresentOrElse(
                                managedGenres::add, // Add if found
                                () -> { // Throw exception if not found
                                    throw new ResourceNotFoundException("Genre with ID " + genreId + " not found.");
                                }
                        );
            }
        }
        return managedGenres;
    }
}
