package com.sagun.url_shortener.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(
        @NotBlank(message = "Username cannot be null, empty, or blank spaces")
        @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username can only contain letters, numbers, dots, underscores, and hyphens")
        String username,

        @NotBlank(message = "First name is required")
        @Pattern(regexp = ".*\\S.*", message = "First name cannot be empty or contain only spaces")
        @Size(max = 50, message = "First name cannot exceed 50 characters")
        String firstName,


        @Size(max = 50, message = "Middle name cannot exceed 50 characters")
        String middleName,

        @NotBlank(message = "Last name is required")
        @Pattern(regexp = ".*\\S.*", message = "Last name cannot be empty or contain only spaces")
        @Size(max = 50, message = "Last name cannot exceed 50 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(
                regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
                message = "Please provide a valid email address"
        )
        String email,

        @NotBlank(message = "Password is required")
        @Pattern(regexp = ".*\\S.*", message = "password cannot be empty or contain only spaces")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        String password



) {}
