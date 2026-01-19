package com.example.urlshortener.service;

import com.example.urlshortener.common.ApplicationConstants;
import com.example.urlshortener.metrics.DomainMetricsService;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;

@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final DomainMetricsService domainMetricsService;

    public UrlShortenerService(
            UrlMappingRepository repository,
            ShortCodeGenerator shortCodeGenerator,
            DomainMetricsService domainMetricsService) {
        this.repository = repository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.domainMetricsService = domainMetricsService;
    }

    public ShortenUrlResponse shortenUrl(String originalUrl) {

        // Count EVERY shorten request (requirement-correct)
        domainMetricsService.recordDomainUsage(originalUrl);

        return repository.findShortCodeByOriginalUrl(originalUrl)
                .map(this::buildResponse)
                .orElseGet(() -> createAndStoreNewMapping(originalUrl));
    }

    public String resolveOriginalUrl(String shortCode) {
        return repository.findOriginalUrlByShortCode(shortCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Short URL not found"));
    }

    private ShortenUrlResponse createAndStoreNewMapping(String originalUrl) {
        String shortCode = shortCodeGenerator.generateNextCode();
        repository.saveMapping(originalUrl, shortCode);
        return buildResponse(shortCode);
    }

    private ShortenUrlResponse buildResponse(String shortCode) {
        return new ShortenUrlResponse(
                ApplicationConstants.BASE_SHORT_URL + shortCode
        );
    }
}