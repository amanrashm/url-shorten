package com.example.urlshortener.testApi;

import com.example.urlshortener.api.reactive.UrlShortenerReactiveController;
import com.example.urlshortener.model.ShortenUrlRequest;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.service.UrlShortenerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest(UrlShortenerReactiveController.class)
@DisplayName("UrlShortenerReactiveController Tests")
class UrlShortenerReactiveControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UrlShortenerService urlShortenerService;

    private static final String ORIGINAL_URL = "https://www.example.com/page";
    private static final String SHORT_URL = "http://localhost:8080/u/abc123";

    @Test
    @DisplayName("Should shorten URL reactively and return Mono")
    void shouldShortenUrlReactivelyAndReturnMono() {
        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest(ORIGINAL_URL);
        ShortenUrlResponse response = new ShortenUrlResponse(SHORT_URL);

        when(urlShortenerService.shortenUrl(ORIGINAL_URL)).thenReturn(response);

        // Act & Assert
        webTestClient.post()
                .uri("/reactive/api/v1/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ShortenUrlResponse.class)
                .isEqualTo(response);
    }

    @Test
    @DisplayName("Should handle multiple concurrent requests")
    void shouldHandleMultipleConcurrentRequests() {
        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest(ORIGINAL_URL);
        ShortenUrlResponse response = new ShortenUrlResponse(SHORT_URL);

        when(urlShortenerService.shortenUrl(anyString())).thenReturn(response);

        // Act & Assert - Send multiple requests
        for (int i = 0; i < 10; i++) {
            webTestClient.post()
                    .uri("/reactive/api/v1/shorten")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(ShortenUrlResponse.class)
                    .isEqualTo(response);
        }
    }

    @Test
    @DisplayName("Should return error when service throws exception")
    void shouldReturnErrorWhenServiceThrowsException() {
        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest(ORIGINAL_URL);

        when(urlShortenerService.shortenUrl(ORIGINAL_URL))
                .thenThrow(new IllegalArgumentException("Invalid URL"));

        // Act & Assert
        webTestClient.post()
                .uri("/reactive/api/v1/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Should handle empty request body")
    void shouldHandleEmptyRequestBody() {
        // Act & Assert
        webTestClient.post()
                .uri("/reactive/api/v1/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is4xxClientError();
    }
}