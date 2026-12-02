package com.apnabhopal.notification.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI: http://localhost:8083/swagger-ui.html  ("Authorize" = the internal API key). */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI notificationOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Apna Bhopal - Notification Service API")
                        .version("v1")
                        .description("Internal service: delivers OTPs by email (or SMS) with retry, circuit breaker and rate limits."))
                .components(new Components().addSecuritySchemes("internalApiKey",
                        new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)
                                .name("X-Internal-Api-Key")))
                .addSecurityItem(new SecurityRequirement().addList("internalApiKey"));
    }
}
