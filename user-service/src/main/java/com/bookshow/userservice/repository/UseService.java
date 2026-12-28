package com.bookshow.userservice.repository;

import com.bookshow.userservice.dto.AuthResponse;
import com.bookshow.userservice.dto.LoginRequest;
import com.bookshow.userservice.dto.RegisterRequest;

public interface UseService {
    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}
