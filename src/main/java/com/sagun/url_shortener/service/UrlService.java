package com.sagun.url_shortener.service;

import com.sagun.url_shortener.Repository.UrlRepository;
import com.sagun.url_shortener.Repository.UserRepository;
import com.sagun.url_shortener.dto.ShortUrlRequestDTO;
import com.sagun.url_shortener.dto.ShortUrlResponseDTO;
import com.sagun.url_shortener.entity.Url;
import com.sagun.url_shortener.entity.User;
import com.sagun.url_shortener.principal.UserPrincipal;
import com.sagun.url_shortener.utils.HybridShortCodeGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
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

    public Page<ShortUrlResponseDTO> getAllMyUrlByPage(UserPrincipal principal, int pageNo, int pageSize){
        String username = Optional.ofNullable(principal.getUsername()).orElseThrow(() -> new BadCredentialsException("Invalid user"));
        User user = userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("User does not exists"));
        Long userId = user.getId();
        Pageable pageable = getPageableByDescCreationDate(pageNo, pageSize);
        return urlRepository.findByUserId(userId, pageable).map(ShortUrlResponseDTO::from);


    }

    @SneakyThrows
    public ResponseEntity<Void> deleteUrl(UserPrincipal principal, String shortCode){
        String username = Optional.ofNullable(principal)
                .map(UserPrincipal::getUsername)
                .orElseThrow(() -> new BadCredentialsException("Invalid user"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User does not exists"));
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new EntityNotFoundException("User does not exists"));
        if(!url.getUser().getUsername().equals(user.getUsername())){
            throw  new AccessDeniedException("You do not have permission to delete this URL");
        }
        urlRepository.delete(url);
        return ResponseEntity.noContent().build();

    }

    private Pageable getPageableByDescCreationDate(int pageNo, int pageSize){
        if(pageNo <= 0){
            throw new IllegalArgumentException("pageNo must be >= 1 and pageSize must be > 0");
        }
        if(pageSize <= 0 ){
            pageSize = 5;
        }
        return PageRequest.of(pageNo-1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

}
