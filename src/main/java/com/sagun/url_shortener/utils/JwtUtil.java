package com.sagun.url_shortener.utils;

import com.sagun.url_shortener.entity.User;
import com.sagun.url_shortener.principal.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private SecretKey key;
    @Getter
    private Long expiration;
    private String secretKey;

    public JwtUtil(
            @Value("${JWT_SECRET_KEY}")
            String secretKey,
            @Value(("${jwt.access-token-expiration}"))
            Long expiration
    ){
        this.secretKey=secretKey;
        this.expiration=expiration;
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username){
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+expiration))
                .signWith(key)
                .compact();
    }

    public Claims extractClaims(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getUsername(String token){
        return extractClaims(token).getSubject();
    }

    public boolean isTokenExpired(String token){
        return extractClaims(token).getExpiration().before(new Date());
    }

    public boolean isValidToken(String token, UserPrincipal principal, String username){
        return principal.getUsername().equals(username) && !isTokenExpired(token);
    }
}
