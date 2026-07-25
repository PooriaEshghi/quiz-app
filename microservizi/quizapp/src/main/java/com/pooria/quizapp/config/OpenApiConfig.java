package com.pooria.quizapp.config;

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
						.title("QuizApp API")
						.description("""
								Monolite quiz (Question + Quiz) — base per il percorso microservizi.
								Prossimo step: split in question-service + quiz-service + Eureka + Gateway.
								""")
						.version("0.0.1"));
	}
}
