package com.sporty.group.jackpot.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger metadata. The spec is served at {@code /v3/api-docs} and the UI at
 * {@code /swagger-ui.html} (provided by springdoc-openapi).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI jackpotOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Jackpot API")
                .description("Publish bets, contribute them to jackpot pools, and evaluate jackpot rewards.")
                .version("v1"));
    }
}
