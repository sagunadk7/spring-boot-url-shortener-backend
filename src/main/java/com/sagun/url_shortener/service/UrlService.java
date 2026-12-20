package com.sagun.url_shortener.service;

import com.sagun.url_shortener.Repository.UrlRepository;
import com.sagun.url_shortener.Repository.UserRepository;
import com.sagun.url_shortener.dto.ShortUrlRequestDTO;
import com.sagun.url_shortener.dto.ShortUrlResponseDTO;
import com.sagun.url_shortener.entity.Url;
import com.sagun.url_shortener.entity.User;
import com.sagun.url_shortener.principal.UserPrincipal;
import com.sagun.url_shortener.utils.HybridShortCodeGenerator;
import io.lettuce.core.ScriptOutputType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final UrlCacheService urlCacheService;

    public ShortUrlResponseDTO createShortUrl(UserPrincipal principal, ShortUrlRequestDTO request){
        
        String username = principal.getUsername();
        if(username == null || username.isEmpty()){
            throw new IllegalArgumentException("Invalid user");
        }
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User does not exists"));
        
        if(!StringUtils.hasText(request.longUrl())){
            throw new IllegalArgumentException("Invalid Long url");
        }

        String shortCode = HybridShortCodeGenerator.generate(user.getId());

        Url url = new Url();
        url.setUser(user);
        url.setOriginalUrl(request.longUrl());
        url.setShortCode(shortCode);

        Url save = urlRepository.save(url);
        return ShortUrlResponseDTO.from(save);

    }

    public ResponseEntity<Void> redirectToOriginalUrl(String shortCode){
        if(shortCode == null || shortCode.length() > 16){
            return ResponseEntity.notFound().build();
        }

        String cachedUrl = urlCacheService.get(shortCode);

        if(cachedUrl != null){
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(cachedUrl))
                    .build();
        }
        Optional<Url> optionalUrl = urlRepository.findByShortCode(shortCode);

        if(optionalUrl.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        Url url = optionalUrl.get();

        if(url.isExpired())  {
            return ResponseEntity.status(HttpStatus.GONE).build();
        }

        urlCacheService.save(shortCode,url.getOriginalUrl());

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url.getOriginalUrl()))
                .build();
    }

}
