package com.ocana.turistica.config;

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

/**
 * Configuración de OpenAPI/Swagger para documentación de la API
 */
@Configuration
public class OpenApiConfig {

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server().url(baseUrl).description("Servidor de Desarrollo"),
                        new Server().url("https://api.ocanaturistica.com").description("Servidor de Producción")
                ))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
    }

    private Info apiInfo() {
        return new Info()
                .title("Ocaña Turística API")
                .description("""
                    API REST para la aplicación de turismo de Ocaña, Norte de Santander.
                    
                    Esta API proporciona endpoints para:
                    - Autenticación y gestión de usuarios
                    - Lugares turísticos, hoteles y restaurantes
                    - Eventos y actividades
                    - Sistema de reseñas y favoritos
                    - Búsqueda y filtrado avanzado
                    
                    ## Autenticación
                    La API utiliza JWT (JSON Web Tokens) para la autenticación. 
                    Para acceder a endpoints protegidos, incluye el token en el header:
                    `Authorization: Bearer <tu-token>`
                    
                    ## Rate Limiting
                    - Endpoints generales: 60 requests/minuto
                    - Endpoints de autenticación: 5 requests/minuto
                    
                    ## Códigos de Estado
                    - 200: Éxito
                    - 201: Creado
                    - 400: Solicitud incorrecta
                    - 401: No autorizado
                    - 403: Prohibido
                    - 404: No encontrado
                    - 429: Demasiadas solicitudes
                    - 500: Error interno del servidor
                    """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("Equipo de Desarrollo")
                        .email("dev@ocanaturistica.com")
                        .url("https://ocanaturistica.com"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer")
                .description("Ingresa tu JWT token. Ejemplo: 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...'");
    }
}