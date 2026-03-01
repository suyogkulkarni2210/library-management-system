package com.example.library.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // Import for JsonIgnoreProperties

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "genres")
@Data
@NoArgsConstructor
@AllArgsConstructor
// Exclude 'books' from Lombok's EqualsAndHashCode and ToString to prevent stack overflow/performance issues
@EqualsAndHashCode(exclude = "books")
@ToString(exclude = "books")
@JsonIgnoreProperties("books") // IMPORTANT: This tells Jackson to ignore the 'books' field when serializing a Genre.
// This breaks the infinite recursion in JSON when a Book tries to serialize its Genres,
// and those Genres try to serialize their Books (including the original Book).
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT UNSIGNED")
    private Long id;

    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    // Inverse side of the Many-to-Many relationship with Book
    // 'mappedBy' indicates that the 'genres' field in the Book entity owns the relationship.
    // This field is excluded from JSON serialization by @JsonIgnoreProperties on the class level.
    @ManyToMany(mappedBy = "genres", fetch = FetchType.LAZY)
    private Set<Book> books = new HashSet<>(); // Initialize to prevent NullPointerException
}
