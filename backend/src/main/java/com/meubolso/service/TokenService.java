package com.meubolso.service;

import java.time.Instant;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.meubolso.entity.AppUser;

@Service
public class TokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(AppUser appUser) {
        Instant now = Instant.now();

        return JWT.create()
                .withSubject(appUser.getEmail())
                .withClaim("id", appUser.getId())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusMillis(expiration)))
                .sign(Algorithm.HMAC256(secret));
    }

    // Retorna o e-mail do usuário se o token for válido, ou null se for inválido/expirado.
    public String validateToken(String token) {
        try {
            return JWT.require(Algorithm.HMAC256(secret))
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException exception) {
            return null;
        }
    }
}
