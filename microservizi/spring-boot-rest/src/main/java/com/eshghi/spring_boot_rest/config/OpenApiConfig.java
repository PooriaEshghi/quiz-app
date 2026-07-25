package com.eshghi.spring_boot_rest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

/**
 * Metadati mostrati in cima a Swagger UI (titolo, versione, descrizione).
 * Del tutto opzionale: senza questo bean springdoc genera comunque la doc,
 * ma con titolo/versione generici.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI().info(new Info()
                .title("Spring Boot REST - Practice API")
                .version("v1")
                .description("API di pratica: Job posts, Students e demo SOAP.")
                .contact(new Contact().name("eshghi")));
    }
}
