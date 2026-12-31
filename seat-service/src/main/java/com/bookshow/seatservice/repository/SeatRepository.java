package com.bookshow.seatservice.repository;

import com.bookshow.seatservice.entity.Seat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, String> {
    List<Seat> findByShowIdOrderByIdAsc(String showId);
    List<Seat> findByShowIdAndSeatNumberIn(String showId,  Collection<String> seatNumber);
}
