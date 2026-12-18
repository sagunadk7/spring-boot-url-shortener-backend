package com.sagun.url_shortener.dto;

import com.sagun.url_shortener.entity.User;

public record LoginResponseDto(
        String accessToken,
        String tokenType,
        Long expiresIn,
        UserResponseDto user
) {

    public static LoginResponseDto from(User user, String accessToken, String tokenType, Long expiresIn){
        return new LoginResponseDto(
                accessToken,
                tokenType,
                expiresIn,
                UserResponseDto.from(user)
        );
    }

}
