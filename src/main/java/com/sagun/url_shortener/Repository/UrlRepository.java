package com.sagun.url_shortener.Repository;

import com.sagun.url_shortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {
    Optional<List<Url>> findByUserId(Long userId);
    Optional<Url>findByShortCode(String shortCode);
    boolean existsByShortCode(String shortCode);
}
