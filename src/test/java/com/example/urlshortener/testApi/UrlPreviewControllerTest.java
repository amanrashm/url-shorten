package com.example.urlshortener.testApi;

import com.example.urlshortener.api.web.UrlPreviewController;
import com.example.urlshortener.repository.UrlMappingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlPreviewController.class)
@DisplayName("UrlPreviewController Tests")
class UrlPreviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlMappingRepository repository;

    private static final String SHORT_CODE = "abc123";
    private static final String ORIGINAL_URL = "https://www.example.com/page";

    @Test
    @DisplayName("Should display multiple URL mappings in table")
    void shouldDisplayMultipleUrlMappingsInTable() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put("code1", "https://example1.com");
        mappings.put("code2", "https://www.example2.com/page");
        mappings.put("code3", "https://example3.com/path");

        when(repository.findAllMappings()).thenReturn(mappings);

        // Act & Assert
        mockMvc.perform(get("/preview/code1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("code1")))
                .andExpect(content().string(containsString("code2")))
                .andExpect(content().string(containsString("code3")))
                .andExpect(content().string(containsString("example1.com")))
                .andExpect(content().string(containsString("example2.com")))
                .andExpect(content().string(containsString("example3.com")));
    }

    @Test
    @DisplayName("Should strip www prefix from domain in preview")
    void shouldStripWwwPrefixFromDomainInPreview() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put(SHORT_CODE, "https://www.example.com/page");

        when(repository.findAllMappings()).thenReturn(mappings);

        // Act & Assert
        mockMvc.perform(get("/preview/" + SHORT_CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("example.com")))
                .andExpect(content().string(containsString("<td>example.com</td>")));
    }

    @Test
    @DisplayName("Should include proper HTML structure")
    void shouldIncludeProperHtmlStructure() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put(SHORT_CODE, ORIGINAL_URL);

        when(repository.findAllMappings()).thenReturn(mappings);

        // Act & Assert
        mockMvc.perform(get("/preview/" + SHORT_CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<html lang=\"en\">")))
                .andExpect(content().string(containsString("<head>")))
                .andExpect(content().string(containsString("<body>")))
                .andExpect(content().string(containsString("<table>")))
                .andExpect(content().string(containsString("<thead>")))
                .andExpect(content().string(containsString("<tbody>")))
                .andExpect(content().string(containsString("</html>")));
    }

    @Test
    @DisplayName("Should include table headers")
    void shouldIncludeTableHeaders() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put(SHORT_CODE, ORIGINAL_URL);

        when(repository.findAllMappings()).thenReturn(mappings);

        // Act & Assert
        mockMvc.perform(get("/preview/" + SHORT_CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<th>Short Code</th>")))
                .andExpect(content().string(containsString("<th>Short URL</th>")))
                .andExpect(content().string(containsString("<th>Original URL</th>")))
                .andExpect(content().string(containsString("<th>Domain</th>")));
    }

    @Test
    @DisplayName("Should include clickable short URL links")
    void shouldIncludeClickableShortUrlLinks() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put(SHORT_CODE, ORIGINAL_URL);

        when(repository.findAllMappings()).thenReturn(mappings);

        String expectedShortUrl = "http://localhost:8080/u/" + SHORT_CODE;

        // Act & Assert
        mockMvc.perform(get("/preview/" + SHORT_CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<a href=\"" + expectedShortUrl + "\"")))
                .andExpect(content().string(containsString("target=\"_blank\"")));
    }

    @Test
    @DisplayName("Should include CSS styling")
    void shouldIncludeCssStyling() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put(SHORT_CODE, ORIGINAL_URL);

        when(repository.findAllMappings()).thenReturn(mappings);

        // Act & Assert
        mockMvc.perform(get("/preview/" + SHORT_CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<style>")))
                .andExpect(content().string(containsString("font-family")))
                .andExpect(content().string(containsString("background-color")))
                .andExpect(content().string(containsString("border-collapse")));
    }

    @Test
    @DisplayName("Should handle domains without www prefix")
    void shouldHandleDomainsWithoutWwwPrefix() throws Exception {
        // Arrange
        Map<String, String> mappings = new LinkedHashMap<>();
        mappings.put(SHORT_CODE, "https://example.com/page");

        when(repository.findAllMappings()).thenReturn(mappings);

        // Act & Assert
        mockMvc.perform(get("/preview/" + SHORT_CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<td>example.com</td>")));
    }
}