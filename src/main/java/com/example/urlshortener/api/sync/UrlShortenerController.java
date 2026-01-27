package com.example.urlshortener.api.sync;

import com.example.urlshortener.metrics.UrlShortenerMetrics;
import com.example.urlshortener.model.ShortenUrlRequest;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.service.RateLimiter;
import com.example.urlshortener.service.UrlShortenerService;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1")
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;
    private final RateLimiter rateLimiter;
    private final UrlShortenerMetrics metrics;

    public UrlShortenerController(UrlShortenerService urlShortenerService,
                                  RateLimiter rateLimiter,
                                  UrlShortenerMetrics metrics) {
        this.urlShortenerService = urlShortenerService;
        this.rateLimiter = rateLimiter;
        this.metrics = metrics;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortenUrlResponse> shortenUrl(
            HttpServletRequest req,
            @Valid @RequestBody ShortenUrlRequest body) {

        metrics.recordShortenRequest();
        String clientIp = req.getRemoteAddr();

        if (!rateLimiter.tryConsume(clientIp)) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            metrics.recordRateLimitExceeded();
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        Timer.Sample sample = metrics.startGenerationTimer();
        try {
            ShortenUrlResponse response = urlShortenerService.shortenUrl(body.originalUrl());
            log.info("Shortened URL: {} -> {}", body.originalUrl(), response.shortUrl());
            return ResponseEntity.ok(response);
        } finally {
            metrics.recordGenerationTime(sample);
        }
    }
}