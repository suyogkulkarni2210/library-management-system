package com.example.library.repository;

import com.example.library.model.Book;
import com.example.library.model.Reservation;
import com.example.library.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByUserAndStatus(User user, String status, Pageable pageable);
    Page<Reservation> findByBookAndStatus(Book book, String status, Pageable pageable);
    Optional<Reservation> findByUserAndBookAndStatus(User user, Book book, String status);
    List<Reservation> findByUserAndStatus(User user, String status);

    // CRITICAL FIX: The return type should be a List, not an Optional<List>
    List<Reservation> findByBookAndStatus(Book book, String status);
}