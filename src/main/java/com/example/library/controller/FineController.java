package com.example.library.controller;

import com.example.library.dto.response.FineResponse; // NEW: Import FineResponse DTO
import com.example.library.service.FineService;
import org.springframework.http.HttpStatus; // Keep for ResponseEntity.status()
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController // Marks this class as a REST Controller
@RequestMapping("/lms/fines") // Base path for all endpoints in this controller (updated to /lms/fines)
public class FineController {

    private final FineService fineService; // Dependency on FineService

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping
    public ResponseEntity<List<FineResponse>> getAllFines() {
        // Service now returns FineResponse DTOs directly
        List<FineResponse> fines = fineService.getAllFines();
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FineResponse> getFineById(@PathVariable Long id) {
        // Service now returns Optional<FineResponse>
        Optional<FineResponse> fine = fineService.getFineById(id);
        return fine.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FineResponse>> getFinesByUser(@PathVariable Long userId) {
        // Service now returns FineResponse DTOs directly
        List<FineResponse> fines = fineService.getFinesByUser(userId);
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/user/{userId}/unpaid")
    public ResponseEntity<List<FineResponse>> getUnpaidFinesByUser(@PathVariable Long userId) {
        // Service now returns FineResponse DTOs directly
        List<FineResponse> fines = fineService.getUnpaidFinesByUser(userId);
        return ResponseEntity.ok(fines);
    }

    @PostMapping("/{id}/mark-paid")
    public ResponseEntity<FineResponse> markFineAsPaid(@PathVariable Long id) {
        // Service now returns FineResponse DTO directly
        FineResponse updatedFine = fineService.markFineAsPaid(id);
        return ResponseEntity.ok(updatedFine);
    }

    // Note: Creating fines will typically be handled internally by the BorrowingRecordService
    // when a book is returned overdue, not directly via a public API endpoint.
    // If you need to expose fine creation (e.g., for manual fine imposition by admin),
    // a separate method with appropriate validation would be added here.
}
