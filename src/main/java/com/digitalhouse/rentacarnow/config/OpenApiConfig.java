package com.digitalhouse.rentacarnow.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rentacarnowOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("RentACarNow API")
                        .version("1.0.0")
                        .description("""
                                API REST de RentACarNow para publicar, buscar y reservar autos.
                                Todas las respuestas vienen envueltas en ApiResponse { status, message, data }.
                                Los endpoints protegidos requieren el header Authorization: Bearer <token>
                                obtenido en POST /api/users/login.
                                Roles: USER, OWNER, EMPLOYEE y ADMIN.
                                """))
                .servers(List.of(new Server().url("http://localhost:8081").description("Local")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pegá el JWT obtenido en /api/users/login (sin el prefijo 'Bearer ').")));
    }
}
