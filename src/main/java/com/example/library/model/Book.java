package com.example.library.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "books") // Maps to the 'books' table in MySQL
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id // Marks this field as the primary key of the table
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Configures auto-incrementing ID for MySQL
    @Column(name = "id", columnDefinition = "INT UNSIGNED") // Maps to 'id' column, explicitly as INT UNSIGNED
    private Long id; // Using Long in Java for auto-incrementing INT UNSIGNED IDs

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "author", nullable = false, length = 100)
    private String author;

    @Column(name = "isbn", unique = true, nullable = false, length = 20)
    private String isbn;

    @Column(name = "publication_year", nullable = false)
    private Integer publicationYear;

    @Column(name = "publisher", nullable = false, length = 100)
    private String publisher;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "total_copies", nullable = false)
    private Integer totalCopies;

    @Column(name = "available_copies", nullable = false)
    private Integer availableCopies;

    // A new field to hold the image URL
    @Column(name = "image_url")
    private String imageUrl;

    // IMPORTANT: Re-enabling the Many-to-Many relationship with Genre
    @ManyToMany(fetch = FetchType.LAZY) // Use LAZY fetching to avoid loading all genres immediately
    @JoinTable(
            name = "book_genres", // The name of the join table that links books and genres
            joinColumns = @JoinColumn(name = "book_id", referencedColumnName = "id", columnDefinition = "INT UNSIGNED"), // Column in book_genres that refers to books
            inverseJoinColumns = @JoinColumn(name = "genre_id", referencedColumnName = "id", columnDefinition = "INT UNSIGNED") // Column in book_genres that refers to genres
    )
    private Set<Genre> genres = new HashSet<>(); // Initialize to prevent NullPointerException and ensure it's modifiable

    // In Book.java
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
// mappedBy points to the 'book' field in the BorrowingRecord entity
// CascadeType.ALL: If a book is deleted, its borrowing records could also be (be careful with this in production!)
// fetch = FetchType.LAZY: Don't load all borrowing records immediately when loading a book
    private Set<BorrowingRecord> borrowingRecords = new HashSet<>();

    // In Book.java
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
// mappedBy points to the 'book' field in the Reservation entity
// CascadeType.ALL: If a book is deleted, its reservations could also be (again, use with caution)
// fetch = FetchType.LAZY: Don't load all reservations immediately
    private Set<Reservation> reservations = new HashSet<>();
}
