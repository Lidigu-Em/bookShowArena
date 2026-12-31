package com.bookshow.seatservice.service;

import com.bookshow.seatservice.dto.SeatChangedEvent;
import com.bookshow.seatservice.dto.SeatRequest;
import com.bookshow.seatservice.dto.SeatResponse;
import com.bookshow.seatservice.entity.Seat;
import com.bookshow.seatservice.enums.SeatStatus;
import com.bookshow.seatservice.exception.ApiException;
import com.bookshow.seatservice.repository.SeaService;
import com.bookshow.seatservice.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class SeatService implements SeaService {

    private final SeatRepository seatRepository;
    private final SeatLockService seatLockService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeats(String showId) {

        List<Seat> seats = seatRepository.findByShowIdOrderByIdAsc(showId);
        if (seats.isEmpty()) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No seats found for show " + showId
            );
        }
        List<String> keys = seats.stream()
                .map(s ->
                        seatLockService.key(showId, s.getSeatNumber()))
                .toList();
        List<String> owners = seatLockService.owners(keys);
        List<SeatResponse> result = new ArrayList<>();
        for (int i=0; i<seats.size(); i++){
            Seat seat = seats.get(i);
            SeatStatus seatStatus = seat.getSeatStatus() == SeatStatus.BOOKED ? SeatStatus.BOOKED
                    : (owners != null && owners.get(i) != null ? SeatStatus.HELD : SeatStatus.AVAILABLE);

            result.add(new SeatResponse(seat.getSeatNumber(), seatStatus));
        }
        return result;
    }

    @Override
    public void holdSeats(SeatRequest request) {
        validateSeatNumbers(request);
        List<Seat> seats = seatRepository
                .findByShowIdAndSeatNumberIn(request.showId(), request.seatNumber());

        if (seats.size() != request.seatNumber().size()){
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Seat number(s)");
        }
        seats.stream().filter(s -> s.getSeatStatus() == SeatStatus.BOOKED).findFirst().ifPresent(
                s -> {
                    throw new
                            ApiException(HttpStatus.CONFLICT, "Seat " + s.getSeatNumber() + " is already booked");
                }
        );
        List<String> locked = new ArrayList<>();
        for (String seatNumber : request.seatNumber()){
            if (seatLockService.tryLock(request.showId(), seatNumber, request.userId())){
                locked.add(seatNumber);
            }else {
                locked.forEach(s -> seatLockService.release(request.showId(), s, request.userId()));
                throw new ApiException(HttpStatus.CONFLICT, "Seat"+ seatNumber+ "is being booked by someone else");
            }
        }
        log.info("user {} holds seats {} for show {}", request.userId(), locked, request.showId());
        locked.forEach(s -> eventPublisher.publishEvent(new SeatChangedEvent(request.showId(), s, "HELD")));


    }

    private void validateSeatNumbers(SeatRequest request) {
        Set<String> uniqueSeatNumbers = new HashSet<>(request.seatNumber());
        if (uniqueSeatNumbers.size() != request.seatNumber().size()){
            throw new ApiException(HttpStatus.BAD_REQUEST, "Duplicate seat numbers are not allowed");
        }
    }

    @Override
    public void confirmSeats(SeatRequest request) {
        validateSeatNumbers(request);
        for (String seatNumber: request.seatNumber()){
            if (!seatLockService.isOwner(request.showId(), seatNumber,request.userId())){
                throw new ApiException(HttpStatus.CONFLICT, "hold expired for seat " + seatNumber );
            }
        }
        List<Seat> seats = seatRepository
                .findByShowIdAndSeatNumberIn(request.showId(), request.seatNumber());

        if (seats.size() != request.seatNumber().size()){
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Seat number(s)");
        }
        for (Seat seat : seats){
            if (seat.getSeatStatus() == SeatStatus.BOOKED){
                throw new ApiException(HttpStatus.CONFLICT, "Seat " + seat.getSeatNumber() + "is already booked");
            }
            seat.setSeatStatus(SeatStatus.BOOKED);
            seat.setBookedBy(request.userId());
        }
       seatRepository.saveAllAndFlush(seats);

        //publish inside the transaction
        request.seatNumber().forEach(
                s -> eventPublisher.publishEvent(new SeatChangedEvent(request.showId(), s,"BOOKED"))
        );

        //release the redis lock
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                request.seatNumber().forEach(seatNumber ->{
                    try {
                        seatLockService.release(
                                request.showId(),
                                seatNumber,
                                request.userId()
                        );
                    }catch (Exception e){
                            log.error("could not release redis lock after booking commit");
                    }
                });
            }
        });

        log.info("Seats {} booked for show {} by user {}", request.seatNumber(), request.showId(), request.userId());

    }

    @Override
    public void releaseSeats(SeatRequest request) {
        validateSeatNumbers(request);
        List<Seat> seats = seatRepository
                .findByShowIdAndSeatNumberIn(request.showId(), request.seatNumber());

        if (seats.size() != request.seatNumber().size()){
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Seat number(s)");
        }
        for (Seat seat : seats){
            if (seat.getSeatStatus() == SeatStatus.BOOKED){
                log.warn("Ignoring release request for already booked seats");
                continue;
            }
            boolean released = seatLockService.release(request.showId(), seat.getSeatNumber(), request.userId());

            if (released){
                eventPublisher.publishEvent(new SeatChangedEvent(
                        request.showId(), seat.getSeatNumber(), "AVAILABLE"
                ));
            }
        }
        log.info("processed release request for seats {} in show {}", request.seatNumber(), request.showId());
    }

}
