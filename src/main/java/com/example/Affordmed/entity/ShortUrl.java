
package com.example.Affordmed.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class ShortUrl {
    @Id
    private String shortcode;

    private String originalUrl;
    private LocalDateTime creationDate;
    private LocalDateTime expiryDate;
    private int totalClicks;

    @OneToMany(mappedBy = "shortUrl", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UrlClick> clicks = new ArrayList<>();


}
