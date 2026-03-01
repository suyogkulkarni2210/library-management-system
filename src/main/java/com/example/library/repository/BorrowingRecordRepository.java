package com.example.library.repository;

import com.example.library.model.Book;
import com.example.library.model.BorrowingRecord;
import com.example.library.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    Page<BorrowingRecord> findByUserAndStatus(User user, String status, Pageable pageable);
    Page<BorrowingRecord> findByBookAndStatus(Book book, String status, Pageable pageable);
    Optional<BorrowingRecord> findByUserAndBookAndStatus(User user, Book book, String status);
    List<BorrowingRecord> findByUserAndStatus(User user, String status);
    List<BorrowingRecord> findByBookAndStatus(Book book, String status);
    List<BorrowingRecord> findByUserAndIsActiveLoanTrue(User user);

    // CRITICAL FIX: The return type should be Optional<BorrowingRecord>
    Optional<BorrowingRecord> findByBookAndIsActiveLoanTrue(Book book);
}