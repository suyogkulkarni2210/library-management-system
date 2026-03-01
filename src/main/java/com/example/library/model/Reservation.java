package com.example.library.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // Import for JsonIgnoreProperties

import java.time.LocalDate;

@Entity
@Table(name = "reservations")
@Data
@AllArgsConstructor
@NoArgsConstructor
// Exclude 'user' and 'book' from Lombok's EqualsAndHashCode and ToString to prevent stack overflow issues
@EqualsAndHashCode(exclude = {"user", "book"})
@ToString(exclude = {"user", "book"})
// IMPORTANT: This tells Jackson to ignore the 'user' and 'book' fields
// when serializing a Reservation. This prevents LazyInitializationException for lazy-loaded fields.
@JsonIgnoreProperties({"user", "book"})
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "INT UNSIGNED")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // Many reservations for one user
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY) // Many reservations for one book
    @JoinColumn(name = "book_id", nullable = false, columnDefinition = "INT UNSIGNED")
    private Book book;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "status", nullable = false, length = 30) // e.g., "PENDING", "COMPLETED", "CANCELLED"
    private String status;

    @Column(name = "pickup_deadline") // Can be null until a pickup date is set
    private LocalDate pickupDeadline;
}
