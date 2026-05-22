package com.bedmaster.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Global OpenAPI/Swagger configuration.
 *
 * Registers a Bearer-JWT security scheme so Swagger UI shows an "Authorize"
 * button: paste the accessToken returned by POST /signin and every subsequent
 * "Try it out" call will include the Authorization header automatically.
 *
 * Access points after startup:
 *   - UI:   http://localhost:8085/swagger-ui.html
 *   - JSON: http://localhost:8085/api-docs
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI bedmasterOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BedMaster API")
                        .version("0.0.1-SNAPSHOT")
                        .description("Hospital bed management — admission, routing, assignment, "
                                + "discharge, EVS, notifications, and operational KPIs.")
                        .contact(new Contact().name("BedMaster Team")))
                // Make every operation require bearer auth by default.
                // Individual endpoints can opt out with @SecurityRequirements({}) if needed.
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the accessToken returned by POST /signin "
                                        + "(no 'Bearer ' prefix needed — Swagger adds it).")));
    }
}
