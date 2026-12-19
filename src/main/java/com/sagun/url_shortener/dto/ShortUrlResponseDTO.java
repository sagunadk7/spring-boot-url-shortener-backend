package com.sagun.url_shortener.dto;

import com.sagun.url_shortener.entity.Url;
import jakarta.servlet.Servlet;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Instant;

public record ShortUrlResponseDTO (
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiredAt
){

    public static ShortUrlResponseDTO from(Url url){
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toString();
        String shortUrl = rootUrl + "/" + url.getShortCode();
        return new ShortUrlResponseDTO(
                url.getShortCode(),
                shortUrl,
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getExpiresAt()
        );
    }

}
