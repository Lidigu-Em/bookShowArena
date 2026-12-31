package com.bookshow.seatservice.enums;

public enum SeatStatus {
    AVAILABLE,
    HELD,//only held in redis not db
    BOOKED
}
