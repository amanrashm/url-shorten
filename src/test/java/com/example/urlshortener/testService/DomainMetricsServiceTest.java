package com.example.urlshortener.testService;

import com.example.urlshortener.metrics.DomainMetricsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DomainMetricsService Tests")
class DomainMetricsServiceTest {

    private DomainMetricsService domainMetricsService;

    @BeforeEach
    void setUp() {
        domainMetricsService = new DomainMetricsService();
    }

    @Test
    @DisplayName("Should record domain usage and increment counter")
    void shouldRecordDomainUsageAndIncrementCounter() {
        // Arrange
        String url = "https://www.example.com/page";

        // Act
        domainMetricsService.recordDomainUsage(url);
        domainMetricsService.recordDomainUsage(url);
        domainMetricsService.recordDomainUsage(url);

        // Assert
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(1);
        assertThat(topDomains).containsEntry("example.com", 3);
    }

    @Test
    @DisplayName("Should strip www prefix from domain")
    void shouldStripWwwPrefixFromDomain() {
        // Arrange
        String urlWithWww = "https://www.example.com/page";
        String urlWithoutWww = "https://example.com/page";

        // Act
        domainMetricsService.recordDomainUsage(urlWithWww);
        domainMetricsService.recordDomainUsage(urlWithoutWww);

        // Assert
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(1);
        assertThat(topDomains).containsEntry("example.com", 2);
    }

    @Test
    @DisplayName("Should return top domains sorted by usage count")
    void shouldReturnTopDomainsSortedByUsageCount() {
        // Arrange
        domainMetricsService.recordDomainUsage("https://example1.com");
        domainMetricsService.recordDomainUsage("https://example1.com");
        domainMetricsService.recordDomainUsage("https://example1.com");

        domainMetricsService.recordDomainUsage("https://example2.com");
        domainMetricsService.recordDomainUsage("https://example2.com");

        domainMetricsService.recordDomainUsage("https://example3.com");

        // Act
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(3);

        // Assert
        assertThat(topDomains).hasSize(3);
        assertThat(topDomains.keySet()).containsExactly("example1.com", "example2.com", "example3.com");
        assertThat(topDomains).containsEntry("example1.com", 3);
        assertThat(topDomains).containsEntry("example2.com", 2);
        assertThat(topDomains).containsEntry("example3.com", 1);
    }

    @Test
    @DisplayName("Should limit results to specified count")
    void shouldLimitResultsToSpecifiedCount() {
        // Arrange
        domainMetricsService.recordDomainUsage("https://example1.com");
        domainMetricsService.recordDomainUsage("https://example2.com");
        domainMetricsService.recordDomainUsage("https://example3.com");
        domainMetricsService.recordDomainUsage("https://example4.com");

        // Act
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(2);

        // Assert
        assertThat(topDomains).hasSize(2);
    }

    @Test
    @DisplayName("Should return empty map when no domains recorded")
    void shouldReturnEmptyMapWhenNoDomainsRecorded() {
        // Act
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(3);

        // Assert
        assertThat(topDomains).isEmpty();
    }

    @Test
    @DisplayName("Should handle concurrent domain recording")
    void shouldHandleConcurrentDomainRecording() throws InterruptedException {
        // Arrange
        String url = "https://example.com";
        int threadCount = 10;
        int iterationsPerThread = 100;

        // Act
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < iterationsPerThread; j++) {
                    domainMetricsService.recordDomainUsage(url);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        // Assert
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(1);
        assertThat(topDomains).containsEntry("example.com", threadCount * iterationsPerThread);
    }

    @Test
    @DisplayName("Should throw exception for invalid URL")
    void shouldThrowExceptionForInvalidUrl() {
        // Arrange
        String invalidUrl = "not-a-valid-url";

        // Act & Assert
        assertThatThrownBy(() -> domainMetricsService.recordDomainUsage(invalidUrl))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid URL");
    }

    @Test
    @DisplayName("Should handle URLs with different protocols")
    void shouldHandleUrlsWithDifferentProtocols() {
        // Arrange
        String httpsUrl = "https://example.com";
        String httpUrl = "http://example.com";

        // Act
        domainMetricsService.recordDomainUsage(httpsUrl);
        domainMetricsService.recordDomainUsage(httpUrl);

        // Assert
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(1);
        assertThat(topDomains).containsEntry("example.com", 2);
    }

    @Test
    @DisplayName("Should handle URLs with paths and query parameters")
    void shouldHandleUrlsWithPathsAndQueryParams() {
        // Arrange
        String url1 = "https://example.com/path/to/page";
        String url2 = "https://example.com/another/path?param=value";

        // Act
        domainMetricsService.recordDomainUsage(url1);
        domainMetricsService.recordDomainUsage(url2);

        // Assert
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(1);
        assertThat(topDomains).containsEntry("example.com", 2);
    }

    @Test
    @DisplayName("Should maintain insertion order in LinkedHashMap")
    void shouldMaintainInsertionOrderInLinkedHashMap() {
        // Arrange
        domainMetricsService.recordDomainUsage("https://example3.com");
        domainMetricsService.recordDomainUsage("https://example3.com");
        domainMetricsService.recordDomainUsage("https://example3.com");

        domainMetricsService.recordDomainUsage("https://example2.com");
        domainMetricsService.recordDomainUsage("https://example2.com");

        domainMetricsService.recordDomainUsage("https://example1.com");

        // Act
        Map<String, Integer> topDomains = domainMetricsService.getTopDomains(3);

        // Assert - Should be ordered by count descending
        assertThat(topDomains.keySet()).containsExactly("example3.com", "example2.com", "example1.com");
    }
}