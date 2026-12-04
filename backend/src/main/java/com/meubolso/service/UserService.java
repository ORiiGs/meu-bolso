package com.meubolso.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.meubolso.dto.UpdatePasswordRequestDTO;
import com.meubolso.dto.UpdateUserRequestDTO;
import com.meubolso.dto.UserResponseDTO;
import com.meubolso.entity.AppUser;
import com.meubolso.exception.BadRequestException;
import com.meubolso.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDTO getProfile(AppUser appUser) {
        return AuthService.toUserResponse(appUser);
    }

    public UserResponseDTO updateName(UpdateUserRequestDTO requestDTO, AppUser appUser) {
        appUser.setName(requestDTO.getName().trim());
        return AuthService.toUserResponse(appUserRepository.save(appUser));
    }

    public void updatePassword(UpdatePasswordRequestDTO requestDTO, AppUser appUser) {
        if (!passwordEncoder.matches(requestDTO.getCurrentPassword(), appUser.getPassword())) {
            throw new BadRequestException("Senha atual incorreta");
        }

        appUser.setPassword(passwordEncoder.encode(requestDTO.getNewPassword()));
        appUserRepository.save(appUser);
    }
}
