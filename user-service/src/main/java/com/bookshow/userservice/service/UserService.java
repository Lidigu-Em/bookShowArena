package com.bookshow.userservice.service;

import com.bookshow.userservice.dto.*;
import com.bookshow.userservice.entity.User;
import com.bookshow.userservice.exception.ApiException;
import com.bookshow.userservice.mapper.UserMapper;
import com.bookshow.userservice.repository.UseService;
import com.bookshow.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements UseService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    private static final String USER_REGISTERED_TOPIC = "user-registered";
    private static final String USER_LOGGED_IN_TOPIC = "user-logged-in";

    @Override
    public AuthResponse register(RegisterRequest request) {

        log.info("Registration request for email: {}", request.email());

        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        publishUserRegisteredEvent(savedUser);

        log.info("User registered successfully: {}", savedUser.getEmail());

        return buildAuthResponse(savedUser);
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        log.info("Login request for email: {}", request.email());

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }
        publishUserLoggedInEvent(user);

        log.info("User logged in successfully: {}", user.getEmail());

        return buildAuthResponse(user);
    }
    private void publishUserRegisteredEvent(User user) {

        UserRegisteredEvent event = new UserRegisteredEvent(
                String.valueOf(user.getId()),
                user.getName(),
                user.getEmail(),
                LocalDateTime.now()
        );
        kafkaTemplate.send(
                USER_REGISTERED_TOPIC,
                String.valueOf(user.getId()),
                event
        ).whenComplete((result, exception) -> {
            if (exception != null) {
                log.error("Failed to publish user registered event",
                        exception);
            } else {
                log.info("User registered event published successfully");
            }
        });
    }
    private void publishUserLoggedInEvent(User user) {

        UserLoggedInEvent event = new UserLoggedInEvent(
                String.valueOf(user.getId()),
                user.getEmail(),
                LocalDateTime.now()
        );

        kafkaTemplate.send(
                USER_LOGGED_IN_TOPIC,
                String.valueOf(user.getId()),
                event
        ).whenComplete((result, exception) -> {

            if (exception != null) {
                log.error("Failed to publish user logged in event",
                        exception);
            } else {
                log.info("User logged in event published successfully");
            }
        });
    }
    private AuthResponse buildAuthResponse(User user) {

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return userMapper.toAuthResponse(
                user,
                accessToken
        );
    }
}