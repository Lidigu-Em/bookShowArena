package com.bookshow.seatservice.repository;

import com.bookshow.seatservice.dto.SeatRequest;
import com.bookshow.seatservice.dto.SeatResponse;

import java.util.List;

public interface SeaService {

    List<SeatResponse> getSeats(String showId);

    void holdSeats(SeatRequest request);

    void confirmSeats(SeatRequest request);

    void releaseSeats(SeatRequest request);
}
