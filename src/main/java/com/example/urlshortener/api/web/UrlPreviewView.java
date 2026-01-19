package com.example.urlshortener.api.web;

public record UrlPreviewView(
        String shortCode,
        String shortUrl,
        String originalUrl,
        String domain
) {}