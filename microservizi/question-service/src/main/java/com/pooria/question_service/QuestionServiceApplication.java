package com.pooria.question_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class QuestionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuestionServiceApplication.class, args);
		String[] linguaggi = {"Java", "Python", "JavaScript", "Go"};

        System.out.println("Numero di elementi: " + linguaggi.length);

        for (int i = 0; i < linguaggi.length; i++) {
            System.out.println("Indice " + i + ": " + linguaggi[i]);
        }

        // Modifica
        linguaggi[1] = "TypeScript";

        // for-each
        for (String linguaggio : linguaggi) {
            System.out.println(linguaggio);
        }
	}

}
