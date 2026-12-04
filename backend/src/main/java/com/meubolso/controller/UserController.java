package com.meubolso.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.meubolso.dto.UpdatePasswordRequestDTO;
import com.meubolso.dto.UpdateUserRequestDTO;
import com.meubolso.dto.UserResponseDTO;
import com.meubolso.security.AuthenticatedUser;
import com.meubolso.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public UserResponseDTO getProfile(Authentication authentication) {
        return userService.getProfile(AuthenticatedUser.from(authentication));
    }

    @PutMapping
    public UserResponseDTO updateName(
            @RequestBody @Valid UpdateUserRequestDTO requestDTO,
            Authentication authentication
    ) {
        return userService.updateName(requestDTO, AuthenticatedUser.from(authentication));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassword(
            @RequestBody @Valid UpdatePasswordRequestDTO requestDTO,
            Authentication authentication
    ) {
        userService.updatePassword(requestDTO, AuthenticatedUser.from(authentication));
    }
}
