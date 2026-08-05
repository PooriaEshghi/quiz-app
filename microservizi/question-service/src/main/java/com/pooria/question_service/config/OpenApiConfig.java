package com.pooria.question_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI questionServiceOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Question Service API")
						.description("""
								Microservizio domande del quiz.
								CRUD + generate / getQuestions / getScore per quiz-service.
								""")
						.version("0.0.1"));
	}
}
