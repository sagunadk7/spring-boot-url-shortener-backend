package com.sagun.url_shortener.controller;

import com.sagun.url_shortener.dto.UserRequestDTO;
import com.sagun.url_shortener.dto.UserResponseDto;
import com.sagun.url_shortener.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/create")
    public UserResponseDto createUserAccount(@Valid @RequestBody UserRequestDTO request){
        return  userService.createUserAccount(request);
    }

}
