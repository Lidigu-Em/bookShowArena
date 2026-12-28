package com.bookshow.userservice.dto;

import java.time.LocalDateTime;

public record UserLoggedInEvent(
        String userId,
        String email,
        LocalDateTime loggedInAt
) {
}
