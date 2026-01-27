package com.example.urlshortener.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DistributedMetricsService {
    private final RedisTemplate<String, String> redis;

    public DistributedMetricsService(RedisTemplate<String, String> redis) {
        this.redis = redis;
    }

    @CircuitBreaker(name = "redis-metrics", fallbackMethod = "recordFallback")
    public void record(String domain) {
        redis.opsForZSet().incrementScore("domains:count", domain, 1);
    }

    @CircuitBreaker(name = "redis-metrics", fallbackMethod = "topFallback")
    public Map<String, Long> top(int limit) {
        Set<ZSetOperations.TypedTuple<String>> topSet = redis.opsForZSet()
                .reverseRangeWithScores("domains:count", 0, limit - 1);

        if (topSet == null || topSet.isEmpty()) {
            return Collections.emptyMap();
        }

        return topSet.stream()
                .collect(Collectors.toMap(
                        ZSetOperations.TypedTuple::getValue,
                        tt -> tt.getScore().longValue()
                ));
    }

    public void recordFallback(String domain, Exception e) {
        log.error("Redis fallback: Failed to record domain: {}", domain, e);
    }

    public Map<String, Long> topFallback(int limit, Exception e) {
        log.error("Redis fallback: Failed to get top domains", e);
        return Collections.emptyMap();
    }
}