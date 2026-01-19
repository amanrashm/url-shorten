package com.example.urlshortener.testApi;

import com.example.urlshortener.api.sync.RedirectController;
import com.example.urlshortener.service.UrlShortenerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RedirectController.class)
@DisplayName("RedirectController Tests")
class RedirectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlShortenerService urlShortenerService;

    private static final String SHORT_CODE = "abc123";
    private static final String ORIGINAL_URL = "https://www.example.com/page";

    @Test
    @DisplayName("Should redirect to original URL with 302 status")
    void shouldRedirectToOriginalUrlWith302Status() throws Exception {
        // Arrange
        when(urlShortenerService.resolveOriginalUrl(SHORT_CODE))
                .thenReturn(ORIGINAL_URL);

        // Act & Assert
        mockMvc.perform(get("/u/" + SHORT_CODE))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", ORIGINAL_URL))
                .andExpect(redirectedUrl(ORIGINAL_URL));
    }

    @Test
    @DisplayName("Should handle short codes with special characters")
    void shouldHandleShortCodesWithSpecialCharacters() throws Exception {
        // Arrange
        String specialCode = "a1B2c3";
        when(urlShortenerService.resolveOriginalUrl(specialCode))
                .thenReturn(ORIGINAL_URL);

        // Act & Assert
        mockMvc.perform(get("/u/" + specialCode))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl(ORIGINAL_URL));
    }

    @Test
    @DisplayName("Should handle URLs with query parameters")
    void shouldHandleUrlsWithQueryParameters() throws Exception {
        // Arrange
        String urlWithParams = "https://example.com/page?param=value&other=test";
        when(urlShortenerService.resolveOriginalUrl(SHORT_CODE))
                .thenReturn(urlWithParams);

        // Act & Assert
        mockMvc.perform(get("/u/" + SHORT_CODE))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl(urlWithParams));
    }

    @Test
    @DisplayName("Should return empty response body on redirect")
    void shouldReturnEmptyResponseBodyOnRedirect() throws Exception {
        // Arrange
        when(urlShortenerService.resolveOriginalUrl(SHORT_CODE))
                .thenReturn(ORIGINAL_URL);

        // Act & Assert
        mockMvc.perform(get("/u/" + SHORT_CODE))
                .andExpect(status().isFound())
                .andExpect(content().string(""));
    }
}