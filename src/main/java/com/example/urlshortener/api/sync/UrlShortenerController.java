package com.example.urlshortener.api.sync;

import com.example.urlshortener.model.ShortenUrlRequest;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;

    public UrlShortenerController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @PostMapping("/shorten")
    public ShortenUrlResponse shortenUrl(
            @Valid @RequestBody ShortenUrlRequest request) {
        return urlShortenerService.shortenUrl(request.originalUrl());
    }
}