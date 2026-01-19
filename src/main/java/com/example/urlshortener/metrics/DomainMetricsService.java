package com.example.urlshortener.metrics;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class DomainMetricsService {

    private final Map<String, AtomicInteger> domainUsageCounter =
            new ConcurrentHashMap<>();

    public void recordDomainUsage(String originalUrl) {
        String domainName = extractDomain(originalUrl);
        domainUsageCounter
                .computeIfAbsent(domainName, key -> new AtomicInteger())
                .incrementAndGet();
    }

    public Map<String, Integer> getTopDomains(int limit) {
        return domainUsageCounter.entrySet()
                .parallelStream()
                .sorted((a, b) ->
                        Integer.compare(b.getValue().get(), a.getValue().get()))
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().get(),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private String extractDomain(String url) {
        String host = URI.create(url).getHost();
        if (host == null) {
            throw new IllegalArgumentException("Invalid URL: " + url);
        }
        return host.startsWith("www.") ? host.substring(4) : host;
    }
}