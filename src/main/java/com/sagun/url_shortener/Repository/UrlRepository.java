package com.sagun.url_shortener.Repository;

import com.sagun.url_shortener.entity.Url;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {
    Page<Url> findByUserId(Long userId, Pageable pageable);
    Optional<Url>findByShortCode(String shortCode);
    boolean existsByShortCode(String shortCode);
    int deleteByShortCode(String shortCode);
}
