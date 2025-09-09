package com.example.demo;

import com.example.Affordmed.entity.ShortUrl;

public class LombokTest {
    public static void main(String[] args) {
        ShortUrl s = new ShortUrl();
        s.setOriginalUrl("https://example.com");
        System.out.println(s.getOriginalUrl());
    }
}
