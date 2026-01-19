package com.example.urlshortener.api.web;

import com.example.urlshortener.common.ApplicationConstants;
import com.example.urlshortener.repository.UrlMappingRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/preview")
public class UrlPreviewController {

    private final UrlMappingRepository repository;

    public UrlPreviewController(UrlMappingRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/{shortCode}", produces = MediaType.TEXT_HTML_VALUE)
    public String previewAllUrls(@PathVariable String shortCode) {

        Map<String, String> allMappings = repository.findAllMappings();

        if (!allMappings.containsKey(shortCode)) {
            throw new IllegalArgumentException("Short URL not found");
        }

        List<UrlPreviewView> views = allMappings.entrySet()
                .stream()
                .map(entry -> buildView(entry.getKey(), entry.getValue()))
                .toList();

        return buildHtmlPage(views);
    }

    private UrlPreviewView buildView(String shortCode, String originalUrl) {
        return new UrlPreviewView(
                shortCode,
                ApplicationConstants.BASE_SHORT_URL + shortCode,
                originalUrl,
                extractDomain(originalUrl)
        );
    }

    private String extractDomain(String url) {
        String host = URI.create(url).getHost();
        return host != null && host.startsWith("www.")
                ? host.substring(4)
                : host;
    }

    private String buildHtmlPage(List<UrlPreviewView> urls) {

        String rows = urls.parallelStream()
                .map(view -> """
                        <tr>
                            <td>%s</td>
                            <td>
                                <a href="%s" target="_blank">%s</a>
                            </td>
                            <td>%s</td>
                            <td>%s</td>
                        </tr>
                        """.formatted(
                        view.shortCode(),
                        view.shortUrl(),
                        view.shortUrl(),
                        view.originalUrl(),
                        view.domain()
                ))
                .reduce("", String::concat);

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>URL Shortener Preview</title>
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            background-color: #f5f5f5;
                            padding: 40px;
                        }
                        table {
                            width: 100%%;
                            border-collapse: collapse;
                            background: white;
                        }
                        th, td {
                            padding: 12px;
                            border-bottom: 1px solid #ddd;
                            text-align: left;
                        }
                        th {
                            background-color: #1976d2;
                            color: white;
                        }
                        tr:hover {
                            background-color: #f1f1f1;
                        }
                        a {
                            color: #1976d2;
                            text-decoration: none;
                            font-weight: bold;
                        }
                    </style>
                </head>
                <body>
                    <h2>URL Shortener – Stored URLs</h2>
                    <table>
                        <thead>
                            <tr>
                                <th>Short Code</th>
                                <th>Short URL</th>
                                <th>Original URL</th>
                                <th>Domain</th>
                            </tr>
                        </thead>
                        <tbody>
                            %s
                        </tbody>
                    </table>
                </body>
                </html>
                """.formatted(rows);
    }
}