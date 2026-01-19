package com.example.urlshortener.testApi;

import com.example.urlshortener.api.sync.MetricsController;
import com.example.urlshortener.common.ApplicationConstants;
import com.example.urlshortener.metrics.DomainMetricsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MetricsController.class)
@DisplayName("MetricsController Tests")
class MetricsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DomainMetricsService domainMetricsService;

    @Test
    @DisplayName("Should return top domains with usage counts")
    void shouldReturnTopDomainsWithUsageCounts() throws Exception {
        // Arrange
        Map<String, Integer> topDomains = new LinkedHashMap<>();
        topDomains.put("example1.com", 10);
        topDomains.put("example2.com", 5);
        topDomains.put("example3.com", 3);

        when(domainMetricsService.getTopDomains(ApplicationConstants.TOP_DOMAIN_LIMIT))
                .thenReturn(topDomains);

        // Act & Assert
        mockMvc.perform(get("/api/v1/metrics/top-domains"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.['example1.com']").value(10))
                .andExpect(jsonPath("$.['example2.com']").value(5))
                .andExpect(jsonPath("$.['example3.com']").value(3));
    }

    @Test
    @DisplayName("Should return empty map when no domains recorded")
    void shouldReturnEmptyMapWhenNoDomainsRecorded() throws Exception {
        // Arrange
        when(domainMetricsService.getTopDomains(ApplicationConstants.TOP_DOMAIN_LIMIT))
                .thenReturn(Map.of());

        // Act & Assert
        mockMvc.perform(get("/api/v1/metrics/top-domains"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("Should limit results based on ApplicationConstants")
    void shouldLimitResultsBasedOnApplicationConstants() throws Exception {
        // Arrange
        Map<String, Integer> topDomains = new LinkedHashMap<>();
        topDomains.put("example1.com", 100);
        topDomains.put("example2.com", 50);
        topDomains.put("example3.com", 25);

        when(domainMetricsService.getTopDomains(ApplicationConstants.TOP_DOMAIN_LIMIT))
                .thenReturn(topDomains);

        // Act & Assert
        mockMvc.perform(get("/api/v1/metrics/top-domains"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(ApplicationConstants.TOP_DOMAIN_LIMIT));
    }

    @Test
    @DisplayName("Should maintain order of domains in response")
    void shouldMaintainOrderOfDomainsInResponse() throws Exception {
        // Arrange
        Map<String, Integer> topDomains = new LinkedHashMap<>();
        topDomains.put("first.com", 30);
        topDomains.put("second.com", 20);
        topDomains.put("third.com", 10);

        when(domainMetricsService.getTopDomains(ApplicationConstants.TOP_DOMAIN_LIMIT))
                .thenReturn(topDomains);

        // Act & Assert
        mockMvc.perform(get("/api/v1/metrics/top-domains"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(
                        "{\"first.com\":30,\"second.com\":20,\"third.com\":10}",
                        true
                ));
    }
}