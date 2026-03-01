package com.example.library.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationCancelRequest {
    @NotNull(message = "Reservation ID cannot be null")
    private Long reservationId;
}
