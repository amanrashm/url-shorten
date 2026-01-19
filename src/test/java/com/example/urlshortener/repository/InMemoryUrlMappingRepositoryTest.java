package com.example.urlshortener.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("InMemoryUrlMappingRepository Tests")
class InMemoryUrlMappingRepositoryTest {

    private InMemoryUrlMappingRepository repository;

    private static final String ORIGINAL_URL = "https://www.example.com/page";
    private static final String SHORT_CODE = "abc123";

    @BeforeEach
    void setUp() {
        repository = new InMemoryUrlMappingRepository();
    }

    @Test
    @DisplayName("Should save and retrieve mapping correctly")
    void shouldSaveAndRetrieveMappingCorrectly() {
        // Act
        repository.saveMapping(ORIGINAL_URL, SHORT_CODE);

        // Assert
        Optional<String> retrievedShortCode = repository.findShortCodeByOriginalUrl(ORIGINAL_URL);
        Optional<String> retrievedOriginalUrl = repository.findOriginalUrlByShortCode(SHORT_CODE);

        assertThat(retrievedShortCode).isPresent().contains(SHORT_CODE);
        assertThat(retrievedOriginalUrl).isPresent().contains(ORIGINAL_URL);
    }

    @Test
    @DisplayName("Should return empty optional when original URL not found")
    void shouldReturnEmptyOptionalWhenOriginalUrlNotFound() {
        // Act
        Optional<String> result = repository.findShortCodeByOriginalUrl("https://notfound.com");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should return empty optional when short code not found")
    void shouldReturnEmptyOptionalWhenShortCodeNotFound() {
        // Act
        Optional<String> result = repository.findOriginalUrlByShortCode("notfound");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should store multiple mappings")
    void shouldStoreMultipleMappings() {
        // Arrange
        String url1 = "https://example1.com";
        String url2 = "https://example2.com";
        String code1 = "code1";
        String code2 = "code2";

        // Act
        repository.saveMapping(url1, code1);
        repository.saveMapping(url2, code2);

        // Assert
        assertThat(repository.findShortCodeByOriginalUrl(url1)).contains(code1);
        assertThat(repository.findShortCodeByOriginalUrl(url2)).contains(code2);
        assertThat(repository.findOriginalUrlByShortCode(code1)).contains(url1);
        assertThat(repository.findOriginalUrlByShortCode(code2)).contains(url2);
    }

    @Test
    @DisplayName("Should override existing mapping when saving with same original URL")
    void shouldOverrideExistingMappingWhenSavingWithSameOriginalUrl() {
        // Arrange
        String newShortCode = "newCode";

        // Act
        repository.saveMapping(ORIGINAL_URL, SHORT_CODE);
        repository.saveMapping(ORIGINAL_URL, newShortCode);

        // Assert
        Optional<String> retrievedCode = repository.findShortCodeByOriginalUrl(ORIGINAL_URL);
        assertThat(retrievedCode).contains(newShortCode);
    }

    @Test
    @DisplayName("Should return all mappings as unmodifiable map")
    void shouldReturnAllMappingsAsUnmodifiableMap() {
        // Arrange
        repository.saveMapping(ORIGINAL_URL, SHORT_CODE);
        repository.saveMapping("https://example2.com", "code2");

        // Act
        Map<String, String> allMappings = repository.findAllMappings();

        // Assert
        assertThat(allMappings).hasSize(2);
        assertThat(allMappings).containsEntry(SHORT_CODE, ORIGINAL_URL);
        assertThat(allMappings).containsEntry("code2", "https://example2.com");
    }

    @Test
    @DisplayName("Should return empty map when no mappings exist")
    void shouldReturnEmptyMapWhenNoMappingsExist() {
        // Act
        Map<String, String> allMappings = repository.findAllMappings();

        // Assert
        assertThat(allMappings).isEmpty();
    }

    @Test
    @DisplayName("Should prevent modification of returned map")
    void shouldPreventModificationOfReturnedMap() {
        // Arrange
        repository.saveMapping(ORIGINAL_URL, SHORT_CODE);
        Map<String, String> allMappings = repository.findAllMappings();

        // Act & Assert
        assertThat(allMappings).isInstanceOf(Map.class);
        // The map should be unmodifiable, attempting to modify should throw exception
        org.junit.jupiter.api.Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> allMappings.put("test", "test")
        );
    }

    @Test
    @DisplayName("Should handle concurrent access to repository")
    void shouldHandleConcurrentAccessToRepository() throws InterruptedException {
        // Arrange
        int threadCount = 10;
        int operationsPerThread = 100;

        // Act
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    String url = "https://example" + threadIndex + "-" + j + ".com";
                    String code = "code" + threadIndex + "-" + j;
                    repository.saveMapping(url, code);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        // Assert
        Map<String, String> allMappings = repository.findAllMappings();
        assertThat(allMappings).hasSize(threadCount * operationsPerThread);
    }

    @Test
    @DisplayName("Should maintain bidirectional mapping consistency")
    void shouldMaintainBidirectionalMappingConsistency() {
        // Arrange
        String url1 = "https://example1.com";
        String url2 = "https://example2.com";
        String code1 = "code1";
        String code2 = "code2";

        // Act
        repository.saveMapping(url1, code1);
        repository.saveMapping(url2, code2);

        // Assert - Both directions should work
        assertThat(repository.findShortCodeByOriginalUrl(url1)).contains(code1);
        assertThat(repository.findOriginalUrlByShortCode(code1)).contains(url1);

        assertThat(repository.findShortCodeByOriginalUrl(url2)).contains(code2);
        assertThat(repository.findOriginalUrlByShortCode(code2)).contains(url2);
    }
}