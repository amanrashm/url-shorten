package com.example.urlshortener.model;

import jakarta.validation.constraints.NotBlank;

public record ShortenUrlRequest(
        @NotBlank String originalUrl
) {}