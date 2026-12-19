package com.sagun.url_shortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ShortUrlRequestDTO(
        @NotBlank(message = "Long url required")
        @Size(min = 3, max = 2048, message = "URL must be between 3 and 2048 characters")
        @URL(message = "Provide a valid URL")
        String longUrl

) {
}
