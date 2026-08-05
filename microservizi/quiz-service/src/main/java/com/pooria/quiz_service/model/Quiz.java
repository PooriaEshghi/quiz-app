package com.pooria.quiz_service.model;

import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Il quiz non possiede le domande: ne conserva solo gli id.
 * I dati della domanda vivono in question-service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Quiz {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String title;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "quiz_question_ids", joinColumns = @JoinColumn(name = "quiz_id"))
	@Column(name = "question_id")
	private List<Integer> questionIds;
}
