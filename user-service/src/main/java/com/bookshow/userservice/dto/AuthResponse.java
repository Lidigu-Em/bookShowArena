package com.bookshow.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthResponse(
        String userId,
        @NotBlank(message = "username required")
        String name,
        @NotBlank(message = "email required")
        @Email(message = "invalid email format")
        String email,
        String accessToken
//        @NotBlank(message = "password required")
//        @Size(min = 6, message = "password at least 6 characters")
//        String password
        ) {
}
