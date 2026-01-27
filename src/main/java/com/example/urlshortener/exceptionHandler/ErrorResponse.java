package com.example.urlshortener.exceptionHandler;

public record ErrorResponse(
        String code,
        String message
) {}
