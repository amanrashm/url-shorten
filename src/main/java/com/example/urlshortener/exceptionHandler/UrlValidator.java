package com.example.urlshortener.exceptionHandler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.net.MalformedURLException;
import java.net.URL;

@Slf4j
@Component
public class UrlValidator {

    public void validate(String urlString) {
        try {
            URL url = new URL(urlString);
            if (!url.getProtocol().matches("https?")) {
                throw new IllegalArgumentException("Only HTTP/HTTPS allowed");
            }
            if (url.getHost() == null || url.getHost().isEmpty()) {
                throw new IllegalArgumentException("Invalid host");
            }
        } catch (MalformedURLException e) {
            log.error("Invalid URL format: {}", urlString, e);
            throw new IllegalArgumentException("Invalid URL format", e);
        }
    }
}
