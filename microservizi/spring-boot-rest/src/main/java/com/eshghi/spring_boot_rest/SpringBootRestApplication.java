package com.eshghi.spring_boot_rest;

import org.springframework.ai.vectorstore.redis.autoconfigure.RedisVectorStoreAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.eshghi.spring_boot_rest.config.SpeechProperties;
import com.eshghi.spring_boot_rest.config.StudentVectorProperties;

/**
 * Esclude l'auto-config Redis VectorStore: lo creiamo solo se
 * {@code app.student-vector.backend} è {@code redis} o {@code both}
 * (vedi {@link com.eshghi.spring_boot_rest.config.RedisVectorConfig}).
 */
@SpringBootApplication(exclude = { RedisVectorStoreAutoConfiguration.class })
@EnableConfigurationProperties({ StudentVectorProperties.class, SpeechProperties.class })
public class SpringBootRestApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBootRestApplication.class, args);
	}

}
