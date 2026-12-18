package com.sagun.url_shortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(
        @NotBlank(message = "Username or email is required and cannot be blank")
        @Size(max = 255, message = "Username or email cannot exceed 255 characters")
        @Pattern(regexp = "^([a-zA-Z0-9._-]{3,30}|[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})$",
                message = "Must be a valid username (3-30 chars) or a valid email address"
        )
        String usernameOrEmail,

        @NotBlank(message = "Password is required and cannot be blank")
        @Size(max = 100, message = "Password cannot exceed 100 characters")
        String password

) {
}
