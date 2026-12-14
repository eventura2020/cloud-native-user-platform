package com.eventura.userservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;

    public JwtService() {
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(loadSecret()));
    }

    private static String loadSecret() {
        String secret = System.getenv("JWT_SECRET");

        if (secret != null && !secret.isBlank()) {
            return secret.trim();
        }

        Path secretPath = Path.of("/run/secrets/jwt_secret");

        try {
            if (Files.isRegularFile(secretPath)) {
                secret = Files.readString(
                        secretPath, StandardCharsets.UTF_8).trim();

                if (!secret.isBlank()) {
                    return secret;
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Não foi possível ler o ficheiro secreto JWT.",
                    exception);
        }

        throw new IllegalStateException(
                "JWT_SECRET não está definida e o ficheiro secreto não está disponível.");
    }

    public String generateToken(String email) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(60, ChronoUnit.MINUTES)))
                .signWith(secretKey)
                .compact();
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.getSubject() != null
                    && !claims.getSubject().isBlank()
                    && claims.getExpiration() != null
                    && claims.getExpiration().after(new Date());
        } catch (io.jsonwebtoken.JwtException
                 | IllegalArgumentException exception) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}