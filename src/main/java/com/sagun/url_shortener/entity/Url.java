package com.sagun.url_shortener.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Url {

    @Id
    @Column(name = "short_code",nullable = false, length = 16)
    private String shortCode;

    @Column(name = "original_url",nullable = false,columnDefinition = "TEXT")
    private String originalUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "is_custom_alias",nullable = false)
    private Boolean isCustomAlias = false;

    @OneToMany(mappedBy = "url",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ClickEvent> clickEvents = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name="expires_at", nullable = false)
    private Instant expiresAt;

    @Version
    private Long version;

    @PrePersist
    public void setExpiration(){
        this.expiresAt = Instant.now().plus(Duration.ofDays(7));
    }

    @Transient
    public boolean isExpired(){
        return this.expiresAt != null && Instant.now().isAfter(this.expiresAt);
    }


}
