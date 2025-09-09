
package com.example.Affordmed.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@Entity
public class UrlClick {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;
    private String ip;
    private String userAgent;

    @ManyToOne
    @JoinColumn(name = "shortcode")
    private ShortUrl shortUrl;
}
