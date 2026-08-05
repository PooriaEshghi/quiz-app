package com.pooria.quiz_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI quizOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("quiz-service API")
						.description("""
								Gestione quiz: crea, serve le domande al client, calcola il punteggio.
								Le domande vivono in question-service, richiamato via Feign.
								Prossimo step: Eureka + Gateway.
								""")
						.version("0.0.1"));
	}
}
