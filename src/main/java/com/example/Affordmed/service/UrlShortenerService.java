
package com.example.Affordmed.service;

import com.example.Affordmed.entity.ShortUrl;
import com.example.Affordmed.entity.UrlClick;
import com.example.Affordmed.repository.ShortUrlRepository;
import com.example.Affordmed.repository.UrlClickRepository;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UrlShortenerService {
    private final ShortUrlRepository shortUrlRepo;
    private final UrlClickRepository clickRepo;

    public UrlShortenerService(ShortUrlRepository shortUrlRepo, UrlClickRepository clickRepo) {
        this.shortUrlRepo = shortUrlRepo;
        this.clickRepo = clickRepo;
    }

    public ShortUrl createShortUrl(String url, Integer validityDays, String shortcode) {
        String code = (shortcode == null || shortcode.isEmpty())
                ? UUID.randomUUID().toString().substring(0, 6)
                : shortcode;

        if (shortUrlRepo.existsById(code)) {
            throw new RuntimeException("Shortcode already exists!");
        }

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setShortcode(code);
        shortUrl.setOriginalUrl(url);
        shortUrl.setCreationDate(LocalDateTime.now());
        shortUrl.setExpiryDate(LocalDateTime.now().plusDays(validityDays != null ? validityDays : 30));
        shortUrl.setTotalClicks(0);

        return shortUrlRepo.save(shortUrl);
    }

    public Optional<ShortUrl> getShortUrl(String shortcode, HttpServletRequest request) {
        Optional<ShortUrl> opt = shortUrlRepo.findById(shortcode);
        if (opt.isPresent()) {
            ShortUrl shortUrl = opt.get();
            if (shortUrl.getExpiryDate().isBefore(LocalDateTime.now())) {
                return Optional.empty(); // expired
            }

            // log click
            UrlClick click = new UrlClick();
            click.setTimestamp(LocalDateTime.now());
            click.setIp(request.getRemoteAddr());
            click.setUserAgent(request.getHeader("User-Agent"));
            click.setShortUrl(shortUrl);

            shortUrl.setTotalClicks(shortUrl.getTotalClicks() + 1);
            shortUrl.getClicks().add(click);

            shortUrlRepo.save(shortUrl);
        }
        return opt;
    }
}
