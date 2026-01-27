package com.example.urlshortener.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RateLimiter {
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private static final int RATE_LIMIT = 100;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    public boolean tryConsume(String ip) {
        Bucket bucket = buckets.computeIfAbsent(ip, k ->
                Bucket4j.builder()
                        .addLimit(Bandwidth.simple(RATE_LIMIT, WINDOW))
                        .build()
        );

        boolean allowed = bucket.tryConsume(1);
        if (!allowed) {
            log.debug("Rate limit exceeded for IP: {}", ip);
        }
        return allowed;
    }
}