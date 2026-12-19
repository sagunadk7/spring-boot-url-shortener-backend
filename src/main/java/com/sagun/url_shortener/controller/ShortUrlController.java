package com.sagun.url_shortener.controller;

import com.sagun.url_shortener.dto.ShortUrlRequestDTO;
import com.sagun.url_shortener.dto.ShortUrlResponseDTO;
import com.sagun.url_shortener.principal.UserPrincipal;
import com.sagun.url_shortener.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ShortUrlController {

    private final UrlService urlService;

    @PostMapping("/api/v1/shorturl")
    public ShortUrlResponseDTO createShortUrl(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                              @Valid  @RequestBody ShortUrlRequestDTO request){
        return urlService.createShortUrl(userPrincipal,request);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortCode){
        return urlService.redirectToOriginalUrl(shortCode);
    }


}
