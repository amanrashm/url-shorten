package com.example.urlshortener.service;

import com.example.urlshortener.common.ApplicationConstants;
import com.example.urlshortener.exceptionHandler.UrlValidator;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.repository.UrlMappingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.net.URI;

@Slf4j
@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final DistributedMetricsService distributedMetricsService;
    private final UrlValidator urlValidator;

    public UrlShortenerService(
            UrlMappingRepository repository,
            ShortCodeGenerator shortCodeGenerator,
            DistributedMetricsService distributedMetricsService,
            UrlValidator urlValidator) {
        this.repository = repository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.distributedMetricsService = distributedMetricsService;
        this.urlValidator = urlValidator;
    }

    @Cacheable(value = "urls", key = "#originalUrl")
    public ShortenUrlResponse shortenUrl(String originalUrl) {
        urlValidator.validate(originalUrl);

        String domain = extractDomain(originalUrl);
        try {
            distributedMetricsService.record(domain);
        } catch (Exception e) {
            log.warn("Failed to record metrics for domain: {}", domain, e);
        }

        return repository.findShortCodeByOriginalUrl(originalUrl)
                .map(existingCode -> {
                    log.debug("Cache hit for URL: {}", originalUrl);
                    return buildResponse(existingCode);
                })
                .orElseGet(() -> createAndStoreNewMapping(originalUrl));
    }

    public String resolveOriginalUrl(String shortCode) {
        return repository.findOriginalUrlByShortCode(shortCode)
                .orElseThrow(() -> {
                    log.warn("Short code not found: {}", shortCode);
                    return new IllegalArgumentException("Short URL not found");
                });
    }

    private ShortenUrlResponse createAndStoreNewMapping(String originalUrl) {
        String shortCode = shortCodeGenerator.generateNextCode();
        repository.saveMapping(originalUrl, shortCode);
        log.info("Created new mapping: {} -> {}", originalUrl, shortCode);
        return buildResponse(shortCode);
    }

    private ShortenUrlResponse buildResponse(String shortCode) {
        return new ShortenUrlResponse(
                ApplicationConstants.BASE_SHORT_URL + shortCode
        );
    }

    private String extractDomain(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            return host != null && host.startsWith("www.")
                    ? host.substring(4)
                    : host;
        } catch (Exception e) {
            log.warn("Failed to extract domain from URL: {}", url, e);
            return "unknown";
        }
    }
}