package com.meubolso.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.meubolso.dto.AuthResponseDTO;
import com.meubolso.dto.LoginRequestDTO;
import com.meubolso.dto.RegisterRequestDTO;
import com.meubolso.dto.UserResponseDTO;
import com.meubolso.entity.AppUser;
import com.meubolso.exception.BadRequestException;
import com.meubolso.exception.UnauthorizedException;
import com.meubolso.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthResponseDTO register(RegisterRequestDTO requestDTO) {
        String email = normalizeEmail(requestDTO.getEmail());

        if (appUserRepository.existsByEmail(email)) {
            throw new BadRequestException("Este e-mail já está cadastrado");
        }

        AppUser appUser = new AppUser();
        appUser.setName(requestDTO.getName().trim());
        appUser.setEmail(email);
        appUser.setPassword(passwordEncoder.encode(requestDTO.getPassword()));

        AppUser savedUser = appUserRepository.save(appUser);
        return buildAuthResponse(savedUser);
    }

    public AuthResponseDTO login(LoginRequestDTO requestDTO) {
        String email = normalizeEmail(requestDTO.getEmail());

        AppUser appUser = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("E-mail ou senha inválidos"));

        if (!passwordEncoder.matches(requestDTO.getPassword(), appUser.getPassword())) {
            throw new UnauthorizedException("E-mail ou senha inválidos");
        }

        return buildAuthResponse(appUser);
    }

    public static UserResponseDTO toUserResponse(AppUser appUser) {
        return new UserResponseDTO(appUser.getId(), appUser.getName(), appUser.getEmail());
    }

    private AuthResponseDTO buildAuthResponse(AppUser appUser) {
        return new AuthResponseDTO(tokenService.generateToken(appUser), toUserResponse(appUser));
    }

    // " Pedro@X.com " e "pedro@x.com" são o mesmo e-mail.
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
