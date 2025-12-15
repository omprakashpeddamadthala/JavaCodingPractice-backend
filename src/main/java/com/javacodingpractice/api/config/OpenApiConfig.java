package com.javacodingpractice.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

        @Value("${spring.profiles.active:dev}")
        private String activeProfile;

        @Bean
        public OpenAPI javaCodingPracticeOpenAPI() {
                // Define Servers
                Server devServer = new Server();
                devServer.setUrl("http://localhost:8080");
                devServer.setDescription("Local Development Server");

                Server prodServer = new Server();
                prodServer.setUrl("https://api.javacodingpractice.com");
                prodServer.setDescription("Production Server");

                // DetermineAuth URL based on profile
                String baseUrl = "prod".equalsIgnoreCase(activeProfile) ? prodServer.getUrl() : devServer.getUrl();
                String authUrl = baseUrl + "/v1/auth/login";

                // Build Description
                String description = """
                                ## 🚀 Java Practice Platform API
                                Welcome to the backend API for **JavaCodingPractice.com**.

                                ### 🔑 Authentication
                                All secured endpoints require a **Bearer Token**.
                                1.  Login via `GET %s` to receive your token.
                                2.  Click **Authorize** (top right) and paste the token.
                                """.formatted(authUrl);

                Contact contact = new Contact()
                                .name("Support Team")
                                .email("support@javacodingpractice.com")
                                .url("https://javacodingpractice.com");

                License license = new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0");

                Info info = new Info()
                                .title("JavaCodingPractice API")
                                .version("v1.0")
                                .contact(contact)
                                .description(description)
                                .license(license);

                return new OpenAPI()
                                .info(info)
                                .servers(List.of(devServer, prodServer)) // Show both for convenience, or filter if
                                                                         // strictly needed
                                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                                .components(new Components().addSecuritySchemes("bearerAuth",
                                                new SecurityScheme()
                                                                .type(SecurityScheme.Type.HTTP)
                                                                .scheme("bearer")
                                                                .bearerFormat("JWT")
                                                                .description("Enter the JWT token obtained from login key")));
        }
}
