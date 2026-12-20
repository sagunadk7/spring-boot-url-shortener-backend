package com.sagun.url_shortener.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UrlCacheService {

    private final StringRedisTemplate redisTemplate;

    public void save(String shortCode, String originalUrl){

        String key = "url:" + shortCode;

        Expiration expiration = Expiration.from(5, TimeUnit.MINUTES);

        redisTemplate.opsForValue().set(
                key,
                originalUrl,
                expiration
        );

    }

    public String get(String shortCode){

        String key = "url:" + shortCode;

        return redisTemplate.opsForValue().get(key);
    }

    public void delete (String shortCode){

        String key = "url:" + shortCode;

        redisTemplate.delete(key);

    }

}
