package com.bookshow.seatservice.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SeatRequest(
        @NotNull(message = "showId is required")
        String showId,
        @NotEmpty(message = "select at least 1 seat")
        @Size(max = 5, message = "you can select at most 5 seats at a time")
        List<String> seatNumber,
        @NotNull(message = "user Id required")
        String userId

) {
}
