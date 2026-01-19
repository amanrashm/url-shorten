package com.example.urlshortener.testService;

import com.example.urlshortener.service.ShortCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ShortCodeGenerator Tests")
class ShortCodeGeneratorTest {

    private ShortCodeGenerator shortCodeGenerator;

    @BeforeEach
    void setUp() {
        shortCodeGenerator = new ShortCodeGenerator();
    }

    @Test
    @DisplayName("Should generate non-null and non-empty short code")
    void shouldGenerateNonNullAndNonEmptyShortCode() {
        // Act
        String shortCode = shortCodeGenerator.generateNextCode();

        // Assert
        assertThat(shortCode).isNotNull().isNotEmpty();
    }

    @Test
    @DisplayName("Should generate unique codes for consecutive calls")
    void shouldGenerateUniqueCodesForConsecutiveCalls() {
        // Act
        String code1 = shortCodeGenerator.generateNextCode();
        String code2 = shortCodeGenerator.generateNextCode();
        String code3 = shortCodeGenerator.generateNextCode();

        // Assert
        assertThat(code1).isNotEqualTo(code2);
        assertThat(code2).isNotEqualTo(code3);
        assertThat(code1).isNotEqualTo(code3);
    }

    @Test
    @DisplayName("Should generate codes containing only Base62 characters")
    void shouldGenerateCodesWithBase62Characters() {
        // Arrange
        String base62Charset = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

        // Act
        for (int i = 0; i < 100; i++) {
            String code = shortCodeGenerator.generateNextCode();

            // Assert
            assertThat(code.chars().allMatch(c -> base62Charset.indexOf(c) >= 0))
                    .isTrue();
        }
    }

    @Test
    @DisplayName("Should generate first code as '1'")
    void shouldGenerateFirstCodeAsOne() {
        // Arrange
        ShortCodeGenerator freshGenerator = new ShortCodeGenerator();

        // Act
        String firstCode = freshGenerator.generateNextCode();

        // Assert
        assertThat(firstCode).isEqualTo("1");
    }

    @Test
    @DisplayName("Should generate incrementing sequence correctly")
    void shouldGenerateIncrementingSequence() {
        // Arrange
        ShortCodeGenerator freshGenerator = new ShortCodeGenerator();

        // Act & Assert
        assertThat(freshGenerator.generateNextCode()).isEqualTo("1");
        assertThat(freshGenerator.generateNextCode()).isEqualTo("2");
        assertThat(freshGenerator.generateNextCode()).isEqualTo("3");
    }

    @RepeatedTest(5)
    @DisplayName("Should generate unique codes across multiple instances")
    void shouldGenerateUniqueCodesAcrossInstances() {
        // Arrange
        Set<String> generatedCodes = new HashSet<>();

        // Act
        for (int i = 0; i < 1000; i++) {
            String code = shortCodeGenerator.generateNextCode();
            generatedCodes.add(code);
        }

        // Assert
        assertThat(generatedCodes).hasSize(1000);
    }

    @Test
    @DisplayName("Should handle large sequence numbers correctly")
    void shouldHandleLargeSequenceNumbers() {
        // Act
        String code;
        for (int i = 0; i < 1000; i++) {
            code = shortCodeGenerator.generateNextCode();
            assertThat(code).isNotNull().isNotEmpty();
        }
    }

    @Test
    @DisplayName("Should generate increasing length codes as sequence grows")
    void shouldGenerateIncreasingLengthCodes() {
        // Arrange
        ShortCodeGenerator freshGenerator = new ShortCodeGenerator();

        // Act
        String code1 = freshGenerator.generateNextCode(); // 1
        String code62;
        for (int i = 2; i <= 62; i++) {
            freshGenerator.generateNextCode();
        }
        code62 = freshGenerator.generateNextCode(); // Should be "10" in base62

        // Assert
        assertThat(code1).hasSize(1);
        assertThat(code62).hasSize(2);
    }
}