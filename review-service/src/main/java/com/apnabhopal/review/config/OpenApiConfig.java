package com.apnabhopal.review.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI: http://localhost:8082/swagger-ui.html  (same JWT as the business service). */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI reviewOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Apna Bhopal - Review Service API")
                        .version("v1")
                        .description("Ratings and reviews (the Enrollment-type service). One review per user per business."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
