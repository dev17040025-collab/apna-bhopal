package com.apnabhopal.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI: http://localhost:8081/swagger-ui.html  ("Authorize" button = paste the JWT). */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI apnaBhopalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Apna Bhopal - Business Service API")
                        .version("v1")
                        .description("Auth (email/mobile OTP + JWT), businesses, categories, banners, owner and admin APIs."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
