package com.example.urlshortener.repository;

import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUrlMappingRepository implements UrlMappingRepository {

    private final Map<String, String> originalToShortCodeMap =
            new ConcurrentHashMap<>();
    private final Map<String, String> shortCodeToOriginalMap =
            new ConcurrentHashMap<>();

    @Override
    public Optional<String> findShortCodeByOriginalUrl(String originalUrl) {
        return Optional.ofNullable(originalToShortCodeMap.get(originalUrl));
    }

    @Override
    public Optional<String> findOriginalUrlByShortCode(String shortCode) {
        return Optional.ofNullable(shortCodeToOriginalMap.get(shortCode));
    }

    @Override
    public void saveMapping(String originalUrl, String shortCode) {
        originalToShortCodeMap.put(originalUrl, shortCode);
        shortCodeToOriginalMap.put(shortCode, originalUrl);
    }

    @Override
    public Map<String, String> findAllMappings() {
        return Collections.unmodifiableMap(shortCodeToOriginalMap);
    }
}