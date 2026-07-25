package com.eshghi.spring_boot_rest.model;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
@Scope("prototype")
@Entity
public class Student {

	@Id
	@GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
	private Integer rollNo;

	private String name;

	private int marks;

	/**
	 * Testo libero dello studente (bio / profilo / note).
	 * Viene convertito in embedding e salvato in pgvector.
	 */
	@Lob
	@Column(columnDefinition = "TEXT")
	private String bio;
}
