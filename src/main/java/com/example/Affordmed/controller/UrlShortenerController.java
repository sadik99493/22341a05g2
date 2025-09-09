
package com.example.Affordmed.controller;

import com.example.Affordmed.entity.ShortUrl;
import com.example.Affordmed.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class UrlShortenerController {
    private final UrlShortenerService service;

    public UrlShortenerController(UrlShortenerService service) {
        this.service = service;
    }

    @PostMapping("/shorturls")
    public ResponseEntity<?> createShortUrl(@RequestBody Map<String, Object> body) {
        String url = (String) body.get("url");
        Integer validity = body.get("validity") != null ? (Integer) body.get("validity") : 30;
        String shortcode = (String) body.get("shortcode");

        ShortUrl shortUrl = service.createShortUrl(url, validity, shortcode);

        return ResponseEntity.ok(Map.of(
                "shortlink", "http://localhost:8080/" + shortUrl.getShortcode(),
                "expiry", shortUrl.getExpiryDate()
        ));
    }

    @GetMapping("/{shortcode}")
    public ResponseEntity<?> getStats(@PathVariable String shortcode, HttpServletRequest request) {
        return service.getShortUrl(shortcode, request)
                .map(shortUrl -> ResponseEntity.ok(Map.of(
                        "originalUrl", shortUrl.getOriginalUrl(),
                        "shortlink", "http://localhost:8080/" + shortcode,
                        "totalClicks", shortUrl.getTotalClicks(),
                        "creationDate", shortUrl.getCreationDate(),
                        "expiryDate", shortUrl.getExpiryDate(),
                        "clickDetails", shortUrl.getClicks()
                )))
                .orElse(ResponseEntity.status(404).body(Map.of("error", "Shortlink not found or expired")));
    }
}
