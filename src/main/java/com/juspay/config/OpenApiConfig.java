package com.juspay.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wallet API - Juspay")
                        .version("1.0.0")
                        .description("Transaction and Wallet Management API built with Spring Boot, featuring JWT authentication, " +
                                "idempotent transactions, and comprehensive error handling. Production-ready API showcasing " +
                                "best practices for financial applications, including proper transaction handling, " +
                                "pessimistic locking for concurrent access, and 99.9% reliability design principles.")
                        .contact(new Contact()
                                .name("Juspay API Team")
                                .email("api@juspay.com")
                                .url("https://github.com/juspay/wallet-api"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Bearer Token for API authentication")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
