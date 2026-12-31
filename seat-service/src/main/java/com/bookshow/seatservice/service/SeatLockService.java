package com.bookshow.seatservice.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * distributed seat lock using redis
 * key = seat:lock:{showId}:{seatNumber}
 * TTL = 5 minutes
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatLockService {

    private final StringRedisTemplate template;
    @Value("${seat.hold-seconds}")
    private long holdSeconds;

    public String key(String showId, String seatNumber){
        return "seat:lock:" + showId + ":" + seatNumber;
    }
    public List<String> owners(List<String> keys){
        return template.opsForValue().multiGet(keys);
    }

    public boolean tryLock(String showId, String seatNumber, String userId ){
        String key = key(showId, seatNumber);
        String owner = String.valueOf(userId);

        Boolean acquired = template.opsForValue()
                .setIfAbsent(key, owner, Duration.ofSeconds(holdSeconds));
        return Boolean.TRUE.equals(acquired);
    }
    public boolean isOwner(String showId, String seatNumber, String userId){
        return String.valueOf(userId).equals(template.opsForValue().get(key(showId, seatNumber)));
    }

    public boolean release( String showId, String seatNumber,  String userId) {
        Long result = template.execute(
                RELEASE_SCRIPT,
                Collections.singletonList(key(showId,seatNumber)),
                String.valueOf(userId)
        );
        return Long.valueOf(1).equals(result);
    }
    private static final DefaultRedisScript<Long> RELEASE_SCRIPT =
            new DefaultRedisScript<>(
                    """
                    if redis.call('GET', KEYS[1]) == ARGV[1] then
                        return redis.call('DEL', KEYS[1])
                    else
                        return 0
                    end
                    """,
                    Long.class
            );
}
