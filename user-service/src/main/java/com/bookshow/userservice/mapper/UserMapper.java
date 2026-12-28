package com.bookshow.userservice.mapper;

import com.bookshow.userservice.dto.AuthResponse;
import com.bookshow.userservice.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public AuthResponse toAuthResponse(
            User user,
            String accessToken
    ) {
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                accessToken
        );
    }
}
