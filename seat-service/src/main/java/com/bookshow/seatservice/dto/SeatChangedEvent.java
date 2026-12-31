package com.bookshow.seatservice.dto;

public record SeatChangedEvent(
        String showId,
        String seatNumber,
        String status
) {
}