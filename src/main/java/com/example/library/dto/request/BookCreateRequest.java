package com.example.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set; // Needed for genres

/**
 * DTO for handling requests to create a new Book.
 * Contains fields necessary for creating a new book, along with validation rules.
 * Does NOT include auto-generated fields like 'id' or server-managed fields.
 * Includes fields for total copies and for associating genres.
 */
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class BookCreateRequest {

    @NotBlank(message = "Title cannot be empty") // Ensures title is not null or an empty string
    @Size(max = 255, message = "Title cannot exceed 255 characters") // Defines valid length
    private String title;

    @NotBlank(message = "Author cannot be empty")
    @Size(max = 100, message = "Author cannot exceed 100 characters")
    private String author;

    @NotBlank(message = "ISBN cannot be empty")
    @Size(max = 20, message = "ISBN cannot exceed 20 characters")
    private String isbn; // ISBN is required and has a max length

    @NotNull(message = "Publication year cannot be null") // Ensures publicationYear is not null
    @Min(value = 1000, message = "Publication year must be a valid year (e.g., 1000 or later)") // Enforces a minimum year
    private Integer publicationYear;

    @NotBlank(message = "Publisher cannot be empty")
    @Size(max = 100, message = "Publisher cannot exceed 100 characters")
    private String publisher;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters") // Description is optional but has max length
    private String description;

    @NotNull(message = "Total copies cannot be null")
    @Min(value = 1, message = "Total copies must be at least 1 for a new book") // New book must have at least 1 copy
    private Integer totalCopies;

    @Size(max = 2000, message = "Image URL cannot exceed 2000 characters") // Validation for the image URL
    private String imageUrl; // New field for the book cover image URL

    // For Many-to-Many relationship with Genre:
    // This DTO accepts a Set of Genre IDs. The service layer will fetch the actual Genre entities.
    private Set<Long> genreIds; // Optional: can be null if no genres are associated during creation
}
