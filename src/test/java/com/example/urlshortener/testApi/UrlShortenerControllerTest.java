package com.example.urlshortener.testApi;

import com.example.urlshortener.api.sync.UrlShortenerController;
import com.example.urlshortener.model.ShortenUrlRequest;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.service.UrlShortenerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlShortenerController.class)
@DisplayName("UrlShortenerController Tests")
class UrlShortenerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UrlShortenerService urlShortenerService;

    private static final String ORIGINAL_URL = "https://www.example.com/page";
    private static final String SHORT_URL = "http://localhost:8080/u/abc123";

    @Test
    @DisplayName("Should shorten URL and return 200 OK")
    void shouldShortenUrlAndReturn200Ok() throws Exception {
        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest(ORIGINAL_URL);
        ShortenUrlResponse response = new ShortenUrlResponse(SHORT_URL);

        when(urlShortenerService.shortenUrl(ORIGINAL_URL)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.shortUrl").value(SHORT_URL));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when URL is blank")
    void shouldReturn400BadRequestWhenUrlIsBlank() throws Exception {
        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest("");

        // Act & Assert
        mockMvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when URL is null")
    void shouldReturn400BadRequestWhenUrlIsNull() throws Exception {
        // Arrange
        String requestJson = "{}";

        // Act & Assert
        mockMvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle valid URL with special characters")
    void shouldHandleValidUrlWithSpecialCharacters() throws Exception {
        // Arrange
        String urlWithParams = "https://example.com/page?param=value&other=test";
        ShortenUrlRequest request = new ShortenUrlRequest(urlWithParams);
        ShortenUrlResponse response = new ShortenUrlResponse(SHORT_URL);

        when(urlShortenerService.shortenUrl(urlWithParams)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortUrl").value(SHORT_URL));
    }

    @Test
    @DisplayName("Should return 400 Bad Request for invalid JSON")
    void shouldReturn400BadRequestForInvalidJson() throws Exception {
        // Arrange
        String invalidJson = "{invalid json}";

        // Act & Assert
        mockMvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 415 Unsupported Media Type when content type is not JSON")
    void shouldReturn415UnsupportedMediaType() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(ORIGINAL_URL))
                .andExpect(status().isUnsupportedMediaType());
    }
}