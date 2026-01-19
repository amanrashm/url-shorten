package com.example.urlshortener.api.reactive;

import com.example.urlshortener.model.ShortenUrlRequest;
import com.example.urlshortener.model.ShortenUrlResponse;
import com.example.urlshortener.service.UrlShortenerService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/reactive/api/v1")
public class UrlShortenerReactiveController {

    private final UrlShortenerService urlShortenerService;

    public UrlShortenerReactiveController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @PostMapping("/shorten")
    public Mono<ShortenUrlResponse> shortenUrl(
            @RequestBody ShortenUrlRequest request) {
        return Mono.fromSupplier(() ->
                urlShortenerService.shortenUrl(request.originalUrl())
        );
    }
}