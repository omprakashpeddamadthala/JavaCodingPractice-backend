package com.javacodingpractice.api.controller;

import com.javacodingpractice.api.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/v1/auth")
@Tag(name = "Authentication", description = "Authentication endpoints")
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @GetMapping("/login")
    @Operation(summary = "Redirect to Frontend", description = "Redirects immediately to the frontend application.")
    @ApiResponse(responseCode = "302", description = "Redirects to frontend application")
    public void login(HttpServletResponse response) throws IOException {
        response.sendRedirect(frontendUrl + "/");
    }

    @GetMapping("/token")
    @Operation(summary = "Initiate Google Login", description = "Redirects to Google OAuth2 login to obtain tokens.")
    @ApiResponse(responseCode = "302", description = "Redirects to Google")
    public void initiateLogin(HttpServletResponse response) throws IOException {
        response.sendRedirect("/oauth2/authorization/google");
    }

    @GetMapping("/me")
    @Operation(summary = "Get Current User", description = "Returns the currently authenticated user details based on the JWT token.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User details retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Missing/Invalid Token)"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("Unauthenticated access attempt to /me");
            return ResponseEntity.status(401).build();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return ResponseEntity.ok((User) principal);
        }

        return ResponseEntity.notFound().build();
    }
}
