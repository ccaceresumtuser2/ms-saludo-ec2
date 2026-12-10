package com.saludo.mssaludo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Título, descripción y versión que muestra Swagger UI (/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI().info(new Info()
                .title("API ms-saludo")
                .description("CRUD de empleados, productos y carros sobre MySQL (base datos_prueba)")
                .version("1.0.0")
                .contact(new Contact().name("Carlos Caceres Ochoa")));
    }
}
