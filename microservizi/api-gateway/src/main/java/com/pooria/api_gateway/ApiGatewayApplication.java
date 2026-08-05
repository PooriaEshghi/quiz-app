package com.pooria.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point unico HTTP verso i microservizi registrati su Eureka.
 * <p>
 * Route esplicite in {@code application.yaml}; discovery locator opzionale
 * abilita anche path generici tipo {@code /question-service/**}.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}
}
