package com.javacodingpractice.api.service;

import io.jsonwebtoken.Claims;
import org.springframework.lang.NonNull;

import java.util.Map;
import java.util.function.Function;

public interface JwtService {

    String extractUsername(String token);

    <T> T extractClaim(String token, Function<Claims, T> claimsResolver);

    @NonNull
    String generateToken(@NonNull String username);

    @NonNull
    String generateToken(@NonNull Map<String, Object> extraClaims, @NonNull String username);

    @NonNull
    String generateRefreshToken(@NonNull String username);

    boolean isTokenValid(String token, String username);
}
