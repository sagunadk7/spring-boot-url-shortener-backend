package com.sagun.url_shortener.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(
        name = "click_events"
)
public class ClickEvent extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "short_code", nullable = false)
    private Url url;

    @Column(name = "referrer",columnDefinition = "TEXT")
    private String referrer;

    @Column(name = "country_code", nullable = false, columnDefinition = "CHAR(2)",length = 2)
    private String countryCode;

    @Column(name = "device_type",length = 20)
    private String deviceType;

}
