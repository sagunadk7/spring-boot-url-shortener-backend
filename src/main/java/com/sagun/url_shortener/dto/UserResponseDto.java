package com.sagun.url_shortener.dto;

import com.sagun.url_shortener.entity.User;

import java.time.Instant;

public record UserResponseDto(
        Long userId,
        String username,
        String firstName,
        String middleName,
        String lastName,
        String email,
        Instant createdAt
) {
    public static UserResponseDto from (User user){
        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getMiddleName(),
                user.getLastName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
