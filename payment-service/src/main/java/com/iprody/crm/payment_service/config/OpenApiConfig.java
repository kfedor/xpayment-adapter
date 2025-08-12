package com.iprody.crm.payment_service.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;

import java.util.List;

@OpenAPIDefinition(
        info = @Info(
                title = "Payment API",
                version = "1.0.0",
                description = "API for working with payments",
                contact = @Contact(
                        name = "Artem"
                )
        ),
        servers = {
                @Server(
                        description = "Development server \"Local ENV\"",
                        url = "http://localhost:8080"
                )
        }
)
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new io.swagger.v3.oas.models.servers.Server()
                                .url("http://localhost:8080")
                                .description("Local HTTP")
                ));
    }
}
