package com.example.urlshortener.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
public class UrlShortenerMetrics {

    private final Counter shortenRequests;
    private final Counter shortcodeCreated;
    private final Counter rateLimitExceeded;
    private final Timer shortcodeGenerationTime;

    public UrlShortenerMetrics(MeterRegistry registry) {
        this.shortenRequests = Counter.builder("url.shorten.requests")
                .description("Total shorten requests")
                .register(registry);

        this.shortcodeCreated = Counter.builder("url.shortcode.created")
                .description("New shortcodes created")
                .register(registry);

        this.rateLimitExceeded = Counter.builder("url.rate.limit.exceeded")
                .description("Rate limit rejections")
                .register(registry);

        this.shortcodeGenerationTime = Timer.builder("url.shortcode.generation.time")
                .description("Shortcode generation latency")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    public void recordShortenRequest() {
        shortenRequests.increment();
    }

    public void recordNewShortcode() {
        shortcodeCreated.increment();
    }

    public void recordRateLimitExceeded() {
        rateLimitExceeded.increment();
    }

    public Timer.Sample startGenerationTimer() {
        return Timer.start();
    }

    public void recordGenerationTime(Timer.Sample sample) {
        sample.stop(shortcodeGenerationTime);
    }
}