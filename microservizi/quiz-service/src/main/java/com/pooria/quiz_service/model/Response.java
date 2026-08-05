package com.pooria.quiz_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Risposta dell'utente a una domanda del quiz (id domanda + scelta).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Response {

	private Integer id;
	private String response;
}
