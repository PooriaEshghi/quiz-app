package com.pooria.quizapp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pooria.quizapp.model.Question;
import com.pooria.quizapp.service.QuestionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/question")
@Tag(name = "Question", description = "CRUD e filtri sulle domande del quiz")
public class QuestionController {

	private final QuestionService questionService;

	public QuestionController(QuestionService questionService) {
		this.questionService = questionService;
	}

	@GetMapping("/allQuestions")
	@Operation(summary = "Elenco di tutte le domande")
	public ResponseEntity<List<Question>> getAllQuestions() {
		return questionService.getAllQuestions();
	}

	@GetMapping("/category/{category}")
	@Operation(summary = "Domande per categoria (es. Java, Python)")
	public ResponseEntity<List<Question>> getQuestionsByCategory(@PathVariable String category) {
		return questionService.getQuestionsByCategory(category);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Dettaglio domanda per id")
	public ResponseEntity<Question> getQuestion(@PathVariable Integer id) {
		return questionService.getQuestion(id);
	}

	@PostMapping("/add")
	@Operation(summary = "Aggiunge una nuova domanda")
	public ResponseEntity<Question> addQuestion(@RequestBody Question question) {
		return questionService.addQuestion(question);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Elimina una domanda")
	public ResponseEntity<Void> deleteQuestion(@PathVariable Integer id) {
		return questionService.deleteQuestion(id);
	}
}
