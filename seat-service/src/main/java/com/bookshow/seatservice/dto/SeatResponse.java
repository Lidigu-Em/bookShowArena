package com.bookshow.seatservice.dto;

import com.bookshow.seatservice.enums.SeatStatus;

public record SeatResponse(
        String seatNumber,
        SeatStatus seatStatus
) {
}
