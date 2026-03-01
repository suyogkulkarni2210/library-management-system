package com.example.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Set; // Needed for genres

/**
 * DTO for handling requests to update an existing Book.
 * Contains fields that can be modified for an existing book, along with validation rules.
 * Does not include auto-generated fields like 'id' (ID comes from the path variable).
 * Includes fields for updating total and available copies, and for associating genres.
 */
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
@NoArgsConstructor
@AllArgsConstructor
public class BookUpdateRequest {

    @NotBlank(message = "Title cannot be empty")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotBlank(message = "Author cannot be empty")
    @Size(max = 100, message = "Author cannot exceed 100 characters")
    private String author;

    @NotBlank(message = "ISBN cannot be empty")
    @Size(max = 20, message = "ISBN cannot exceed 20 characters")
    private String isbn; // ISBN can be updated, but care should be taken with uniqueness

    @NotNull(message = "Publication year cannot be null")
    @Min(value = 1000, message = "Publication year must be a valid year (e.g., 1000 or later)")
    private Integer publicationYear;

    @NotBlank(message = "Publisher cannot be empty")
    @Size(max = 100, message = "Publisher cannot exceed 100 characters")
    private String publisher;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Total copies cannot be null")
    @Min(value = 0, message = "Total copies cannot be negative") // Can be 0 if all copies are gone
    private Integer totalCopies;

    @NotNull(message = "Available copies cannot be null")
    @Min(value = 0, message = "Available copies cannot be negative")
    private Integer availableCopies; // Allows direct update for inventory adjustments

    @Size(max = 2000, message = "Image URL cannot exceed 2000 characters")
    private String imageUrl; // New field for the book cover image URL

    // We use a Set of Long (Genre IDs) here. The service layer will fetch the actual Genre entities.
    private Set<Long> genreIds; // Optional: can be null if no genre updates are provided
}
