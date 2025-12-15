package com.javacodingpractice.api.service.impl;

import com.javacodingpractice.api.model.User;
import com.javacodingpractice.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        processOAuth2User(oauth2User, userRequest.getClientRegistration().getRegistrationId());
        return oauth2User;
    }

    private void processOAuth2User(OAuth2User oauth2User, String provider) {
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String providerId = oauth2User.getName(); // subject generic

        if (email == null) {
            throw new IllegalArgumentException("Email cannot be null from OAuth2 provider");
        }

        userRepository.findByEmail(email).ifPresentOrElse(
                user -> {
                    user.setName(name);
                    user.setProvider(provider);
                    user.setProviderId(providerId);
                    userRepository.save(user);
                },
                () -> {
                    User newUser = User.builder()
                            .email(email)
                            .name(name)
                            .provider(provider)
                            .providerId(providerId)
                            .role("ROLE_USER")
                            .build();
                    userRepository.save(java.util.Objects.requireNonNull(newUser));
                });
    }
}
