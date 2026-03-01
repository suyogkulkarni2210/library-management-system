package com.example.library.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // Import for JsonIgnoreProperties

@Entity
@Table(name="borrowing_records")
@Data // Generates getters, setters, equals, hashCode, and toString
@AllArgsConstructor
@NoArgsConstructor
// Exclude 'user', 'book', and 'fine' from Lombok's EqualsAndHashCode and ToString
// to prevent circular references and potential stack overflow issues during serialization or logging.
@EqualsAndHashCode(exclude = {"user", "book", "fine"})
@ToString(exclude = {"user", "book", "fine"})
// IMPORTANT: This annotation tells Jackson (the JSON serialization library) to ignore
// these specific fields when converting a BorrowingRecord object to JSON.
// This prevents 'LazyInitializationException' which occurs when Jackson tries to
// access a lazy-loaded relationship (User, Book, Fine) after the Hibernate session has closed,
// leading to a 500 Internal Server Error in your API responses.
@JsonIgnoreProperties({"user", "book", "fine"})
public class BorrowingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id", columnDefinition = "INT UNSIGNED")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // Lazy fetching for performance
    @JoinColumn(name="user_id", nullable=false, columnDefinition = "INT UNSIGNED")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY) // Lazy fetching for performance
    @JoinColumn(name = "book_id", nullable=false, columnDefinition="INT UNSIGNED")
    private Book book;

    @Column(name="borrow_date", nullable=false)
    private LocalDate borrowDate;

    @Column(name="due_date", nullable=false)
    private LocalDate dueDate;

    @Column(name="return_date", nullable=true) // This column is nullable
    private LocalDate returnDate;

    // This attribute will be managed by the service layer
    @Column(name="is_active_loan", nullable=false)
    private boolean isActiveLoan;

    @Column(name="status", nullable=false, length=20) // e.g., "BORROWED", "RETURNED", "OVERDUE"
    private String status;

    // This represents the one-to-one relationship with Fine.
    @OneToOne(mappedBy = "borrowingRecord", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Fine fine;

    public boolean getIsActiveLoan() {
        return isActiveLoan;
    }
    public void setIsActiveLoan(boolean isActiveLoan) {
        this.isActiveLoan = isActiveLoan;
    }
}
