package com.javacodingpractice.api.config;

import com.javacodingpractice.api.model.User;
import com.javacodingpractice.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminUserConfig {

    private final UserRepository userRepository;

    @Bean
    public CommandLineRunner forceAdminUser() {
        return args -> {
            String adminEmail = "omprakashornold@gmail.com";
            Optional<User> userOpt = userRepository.findByEmail(adminEmail);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (!"ADMIN".equals(user.getRole())) {
                    log.info("Forcing user {} to ADMIN role...", adminEmail);
                    user.setRole("ADMIN");
                    userRepository.save(user);
                    log.info("User {} is now ADMIN.", adminEmail);
                } else {
                    log.info("User {} is already ADMIN.", adminEmail);
                }
            } else {
                log.warn("User {} not found in database. Cannot set as ADMIN until they log in.", adminEmail);
            }
        };
    }
}
