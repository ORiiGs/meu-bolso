package com.meubolso.security;

import org.springframework.security.core.Authentication;

import com.meubolso.entity.AppUser;
import com.meubolso.exception.UnauthorizedException;

// Pega o usuário logado a partir do Authentication recebido no controller.
public final class AuthenticatedUser {

    private AuthenticatedUser() {
    }

    public static AppUser from(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUser appUser)) {
            throw new UnauthorizedException("Usuário não autenticado");
        }

        return appUser;
    }
}
