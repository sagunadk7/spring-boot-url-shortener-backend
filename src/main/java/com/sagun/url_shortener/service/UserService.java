package com.sagun.url_shortener.service;

import com.sagun.url_shortener.Repository.UserRepository;
import com.sagun.url_shortener.dto.UserRequestDTO;
import com.sagun.url_shortener.dto.UserResponseDto;
import com.sagun.url_shortener.entity.User;
import com.sagun.url_shortener.exceptions.EmailAlreadyExistsException;
import com.sagun.url_shortener.exceptions.UsernameAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDto createUserAccount(UserRequestDTO request){
        if(userRepository.existsByUsername(request.username())){
            throw new UsernameAlreadyExistsException("username is  already taken");
        }
        if(userRepository.existsByEmail(request.email())){
            throw new EmailAlreadyExistsException("Email is already taken");
        }
        User user = new User();
        user.setUsername(request.username().trim().toLowerCase(Locale.ROOT));
        user.setFirstName(request.firstName().trim());
        if(request.middleName() != null && !request.middleName().isBlank()){
            user.setMiddleName(request.middleName().trim().toLowerCase(Locale.ROOT));
        }
        user.setLastName(request.lastName().trim());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()).trim());
        User save = userRepository.save(user);
        return UserResponseDto.from(save);
    }


}
