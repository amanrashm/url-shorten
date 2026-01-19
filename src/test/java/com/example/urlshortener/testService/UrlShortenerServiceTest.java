package com.example.urlshortener.testService;

import com.example.urlshortener.common.ApplicationConstants;
import com.example.urlshortener.metrics.DomainMetricsService;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.ShortCodeGenerator;
import com.example.urlshortener.service.UrlShortenerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UrlShortenerService Tests")
class UrlShortenerServiceTest {

    @Mock
    private UrlMappingRepository repository;

    @Mock
    private ShortCodeGenerator shortCodeGenerator;

    @Mock
    private DomainMetricsService domainMetricsService;

    @InjectMocks
    private UrlShortenerService urlShortenerService;

    private static final String ORIGINAL_URL = "https://www.example.com/page";
    private static final String SHORT_CODE = "abc123";
    private static final String EXPECTED_SHORT_URL = ApplicationConstants.BASE_SHORT_URL + SHORT_CODE;

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("Should create new short URL when original URL not found")
    void shouldCreateNewShortUrlWhenOriginalUrlNotFound() {
        // Arrange
        when(repository.findShortCodeByOriginalUrl(ORIGINAL_URL))
                .thenReturn(Optional.empty());
        when(shortCodeGenerator.generateNextCode()).thenReturn(SHORT_CODE);
        doNothing().when(repository).saveMapping(ORIGINAL_URL, SHORT_CODE);
        doNothing().when(domainMetricsService).recordDomainUsage(ORIGINAL_URL);

        // Act
        ShortenUrlResponse response = urlShortenerService.shortenUrl(ORIGINAL_URL);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.shortUrl()).isEqualTo(EXPECTED_SHORT_URL);

        verify(domainMetricsService, times(1)).recordDomainUsage(ORIGINAL_URL);
        verify(repository, times(1)).findShortCodeByOriginalUrl(ORIGINAL_URL);
        verify(shortCodeGenerator, times(1)).generateNextCode();
        verify(repository, times(1)).saveMapping(ORIGINAL_URL, SHORT_CODE);
    }

    @Test
    @DisplayName("Should return existing short URL when original URL already exists")
    void shouldReturnExistingShortUrlWhenOriginalUrlExists() {
        // Arrange
        when(repository.findShortCodeByOriginalUrl(ORIGINAL_URL))
                .thenReturn(Optional.of(SHORT_CODE));
        doNothing().when(domainMetricsService).recordDomainUsage(ORIGINAL_URL);

        // Act
        ShortenUrlResponse response = urlShortenerService.shortenUrl(ORIGINAL_URL);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.shortUrl()).isEqualTo(EXPECTED_SHORT_URL);

        verify(domainMetricsService, times(1)).recordDomainUsage(ORIGINAL_URL);
        verify(repository, times(1)).findShortCodeByOriginalUrl(ORIGINAL_URL);
        verify(shortCodeGenerator, never()).generateNextCode();
        verify(repository, never()).saveMapping(anyString(), anyString());
    }

    @Test
    @DisplayName("Should record domain metrics for every shorten request")
    void shouldRecordDomainMetricsForEveryRequest() {
        // Arrange
        when(repository.findShortCodeByOriginalUrl(ORIGINAL_URL))
                .thenReturn(Optional.of(SHORT_CODE));
        doNothing().when(domainMetricsService).recordDomainUsage(ORIGINAL_URL);

        // Act
        urlShortenerService.shortenUrl(ORIGINAL_URL);
        urlShortenerService.shortenUrl(ORIGINAL_URL);

        // Assert
        verify(domainMetricsService, times(2)).recordDomainUsage(ORIGINAL_URL);
    }

    @Test
    @DisplayName("Should resolve original URL when valid short code provided")
    void shouldResolveOriginalUrlWhenValidShortCode() {
        // Arrange
        when(repository.findOriginalUrlByShortCode(SHORT_CODE))
                .thenReturn(Optional.of(ORIGINAL_URL));

        // Act
        String resolvedUrl = urlShortenerService.resolveOriginalUrl(SHORT_CODE);

        // Assert
        assertThat(resolvedUrl).isEqualTo(ORIGINAL_URL);
        verify(repository, times(1)).findOriginalUrlByShortCode(SHORT_CODE);
    }

    @Test
    @DisplayName("Should throw exception when short code not found")
    void shouldThrowExceptionWhenShortCodeNotFound() {
        // Arrange
        String invalidShortCode = "invalid";
        when(repository.findOriginalUrlByShortCode(invalidShortCode))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> urlShortenerService.resolveOriginalUrl(invalidShortCode))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Short URL not found");

        verify(repository, times(1)).findOriginalUrlByShortCode(invalidShortCode);
    }

    @Test
    @DisplayName("Should handle multiple different URLs correctly")
    void shouldHandleMultipleDifferentUrls() {
        // Arrange
        String url1 = "https://www.example1.com";
        String url2 = "https://www.example2.com";
        String code1 = "code1";
        String code2 = "code2";

        when(repository.findShortCodeByOriginalUrl(url1)).thenReturn(Optional.empty());
        when(repository.findShortCodeByOriginalUrl(url2)).thenReturn(Optional.empty());
        when(shortCodeGenerator.generateNextCode()).thenReturn(code1, code2);

        // Act
        ShortenUrlResponse response1 = urlShortenerService.shortenUrl(url1);
        ShortenUrlResponse response2 = urlShortenerService.shortenUrl(url2);

        // Assert
        assertThat(response1.shortUrl()).isEqualTo(ApplicationConstants.BASE_SHORT_URL + code1);
        assertThat(response2.shortUrl()).isEqualTo(ApplicationConstants.BASE_SHORT_URL + code2);
        verify(domainMetricsService, times(1)).recordDomainUsage(url1);
        verify(domainMetricsService, times(1)).recordDomainUsage(url2);
    }
}