package com.example.library.repository;

import com.example.library.model.BorrowingRecord;
import com.example.library.model.Fine;
import com.example.library.model.User;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {
    // Custom query methods:
     List<Fine> findByUser(User user);
     List<Fine> findByStatus(String status);
     Fine findByBorrowingRecord(BorrowingRecord borrowingRecord);

    List<Fine> findByUserAndStatus(User user, String unpaid);
}