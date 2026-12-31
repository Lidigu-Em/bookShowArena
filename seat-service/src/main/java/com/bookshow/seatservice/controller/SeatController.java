package com.bookshow.seatservice.controller;

import com.bookshow.seatservice.dto.SeatRequest;
import com.bookshow.seatservice.dto.SeatResponse;
import com.bookshow.seatservice.service.SeatService;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/v1/seats")
@RequiredArgsConstructor
public class SeatController {


    private final SeatService seatService;

    @GetMapping("/show/{showId}")
    public List<SeatResponse> getSeats(
            @PathVariable String showId
    ){
        return seatService.getSeats(showId);
    }
    @PostMapping("/internal/hold")
    public ResponseEntity<Void> hold(
            @Valid @RequestBody SeatRequest request
            ){
        seatService.holdSeats(request);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/internal/confirm")
    public ResponseEntity<Void> confirm(
            @Valid @RequestBody SeatRequest request
    ){
        seatService.confirmSeats(request);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/internal/release")
    public ResponseEntity<Void> release(
            @Valid @RequestBody SeatRequest request
    ){
        seatService.releaseSeats(request);
        return ResponseEntity.ok().build();
    }
}
