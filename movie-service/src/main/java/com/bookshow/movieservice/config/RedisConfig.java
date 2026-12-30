package com.bookshow.movieservice.config;


import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.time.Duration;

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory connectionFactory
    ) {

        RedisCacheConfiguration defaultConfig =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(10))
                        .disableCachingNullValues();

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withCacheConfiguration(
                        "movies",
                        defaultConfig.entryTtl(Duration.ofMinutes(15))
                )
                .withCacheConfiguration(
                        "movie",
                        defaultConfig.entryTtl(Duration.ofMinutes(30))
                )
                .withCacheConfiguration(
                        "movieShows",
                        defaultConfig.entryTtl(Duration.ofMinutes(5))
                )
                .withCacheConfiguration(
                        "shows",
                        defaultConfig.entryTtl(Duration.ofMinutes(5))
                )
                .build();
    }
}
