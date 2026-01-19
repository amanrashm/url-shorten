package com.example.urlshortener.repository;

import java.util.Map;
import java.util.Optional;

public interface UrlMappingRepository {

    Optional<String> findShortCodeByOriginalUrl(String originalUrl);

    Optional<String> findOriginalUrlByShortCode(String shortCode);

    void saveMapping(String originalUrl, String shortCode);

    Map<String, String> findAllMappings();
}
