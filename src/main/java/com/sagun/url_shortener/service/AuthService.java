package com.sagun.url_shortener.service;

import com.sagun.url_shortener.Repository.UserRepository;
import com.sagun.url_shortener.dto.LoginRequestDto;
import com.sagun.url_shortener.dto.LoginResponseDto;
import com.sagun.url_shortener.entity.User;
import com.sagun.url_shortener.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponseDto login(LoginRequestDto request){

        String identifier = request.usernameOrEmail().trim();

        User user = !identifier.contains("@")
                ? userRepository.findByUsername(identifier)
                    .orElseThrow(() -> new BadCredentialsException("Invalid credentials"))
                : userRepository.findByEmail(identifier)
                    .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new BadCredentialsException("Invalid credentials");
        }

        String accessToken = jwtUtil.generateToken(user.getUsername());
        String accessType = "Bearer";
        Long expiration = jwtUtil.getExpiration();

        return LoginResponseDto.from(user,accessToken,accessType,expiration);

    }


}
