package com.javacodingpractice.api.security;

import com.javacodingpractice.api.service.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final com.javacodingpractice.api.service.UserService userService;
    
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;
    
    public OAuth2LoginSuccessHandler(JwtService jwtService, com.javacodingpractice.api.service.UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email"); // unique identifier

        if (email == null) {
            throw new ServletException("Email not found in OAuth2 provider response");
        }

        String accessToken = jwtService.generateToken(java.util.Objects.requireNonNull(email));
        String refreshToken = jwtService.generateRefreshToken(email);

        String role = "USER";
        // Check for default admin
        if ("omprakashornold@gmail.com".equalsIgnoreCase(email)) {
            role = "ADMIN";
            updateAdminRole(email);
        }

        String name = oAuth2User.getAttribute("name");

        String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/callback")
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .queryParam("name", name)
                .queryParam("email", email)
                .queryParam("role", role)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private void updateAdminRole(String email) {
        try {
            userService.findByEmail(email).ifPresent(user -> {
                if (!"ADMIN".equals(user.getRole())) {
                    user.setRole("ADMIN");
                    userService.save(user);
                }
            });
        } catch (Exception e) {
            logger.error("Failed to update admin role for user: " + email, e);
        }
    }
}
