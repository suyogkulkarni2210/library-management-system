package com.example.library.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BorrowingRecordReturnRequest {

    @NotNull(message = "Borrowing Record ID cannot be null")
    private Long recordId;
}
