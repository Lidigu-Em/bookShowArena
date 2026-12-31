package com.bookshow.seatservice.entity;

import com.bookshow.seatservice.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "seats",
uniqueConstraints = @UniqueConstraint(
        columnNames = {"show_id", "seat_number"}
))
@AllArgsConstructor
@NoArgsConstructor
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String showId;
    private String seatNumber;
    @Enumerated(EnumType.STRING)
    private SeatStatus seatStatus;
    private String bookedBy;
    @Version
    private Long version;


}
