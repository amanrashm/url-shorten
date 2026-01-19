package com.example.urlshortener.api.sync;

import com.example.urlshortener.common.ApplicationConstants;
import com.example.urlshortener.metrics.DomainMetricsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/metrics")
public class MetricsController {

    private final DomainMetricsService domainMetricsService;

    public MetricsController(DomainMetricsService domainMetricsService) {
        this.domainMetricsService = domainMetricsService;
    }

    @GetMapping("/top-domains")
    public Map<String, Integer> getTopDomains() {
        return domainMetricsService.getTopDomains(
                ApplicationConstants.TOP_DOMAIN_LIMIT
        );
    }
}