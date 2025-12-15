package com.javacodingpractice.api.security;

import com.javacodingpractice.api.service.JwtService;
import com.javacodingpractice.api.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserService userService; // To load user details if needed for full context

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        // Simple validation handling
        try {
            userEmail = jwtService.extractUsername(jwt);
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // In a stateless JWT setup, we trust the token. We can load user from DB to
                // check existence/roles.
                // For performance, we might skip DB load if claims have roles, but let's be
                // safe and load.
                userService.findAll().stream() // Inefficient lookup, better to add findByEmail in service interface
                        .filter(u -> u.getEmail().equals(userEmail))
                        .findFirst()
                        .ifPresent(user -> {
                            if (jwtService.isTokenValid(jwt, user.getEmail())) {
                                var authToken = new UsernamePasswordAuthenticationToken(
                                        user,
                                        null,
                                        Collections.emptyList() // Roles/Authorities
                                );
                                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                                SecurityContextHolder.getContext().setAuthentication(authToken);
                            }
                        });
            }
        } catch (Exception e) {
            // Token invalid or expired
        }

        filterChain.doFilter(request, response);
    }
}
