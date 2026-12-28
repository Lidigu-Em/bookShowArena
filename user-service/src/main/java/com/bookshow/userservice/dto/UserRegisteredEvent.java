package com.bookshow.userservice.dto;

import java.time.LocalDateTime;

public record UserRegisteredEvent(
        String userId,
        String name,
        String email,
        LocalDateTime registeredAt
) {
}
