package com.example.urlshortener.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ShortenUrlRequest(
        @NotBlank(message = "URL cannot be blank")
        @Size(min = 5, max = 2048, message = "URL must be between 5 and 2048 characters")
        @Pattern(
                regexp = "^https?://.+",
                message = "URL must start with http:// or https://"
        )
        String originalUrl
) {}
