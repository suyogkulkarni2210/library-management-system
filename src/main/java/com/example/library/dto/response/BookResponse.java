package com.example.library.dto.response;

import lombok.Data;
import java.util.Set; // For the set of genres

@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer publicationYear;
    private String publisher;
    private String description;
    private Integer totalCopies;
    private Integer availableCopies;
    private String imageUrl;
    private Set<GenreResponse> genres; // Nested DTO for genres
}
