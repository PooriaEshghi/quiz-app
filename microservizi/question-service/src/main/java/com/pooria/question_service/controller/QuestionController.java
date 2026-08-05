package com.pooria.question_service.controller;

import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pooria.question_service.model.Question;
import com.pooria.question_service.model.QuestionWrapper;
import com.pooria.question_service.model.Response;
import com.pooria.question_service.service.QuestionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/question")
@Tag(name = "Question", description = "CRUD domande + API per quiz-service (generate / getQuestions / getScore)")
public class QuestionController {

	private final QuestionService questionService;
	private final Environment environment;

	public QuestionController(QuestionService questionService, Environment environment) {
		this.questionService = questionService;
		this.environment = environment;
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

	@GetMapping("/generate")
	@Operation(summary = "Id di N domande casuali per categoria (per quiz-service)")
	public ResponseEntity<List<Integer>> getQuestionsForQuiz(
			@RequestParam String category,
			@RequestParam int numQ) {
		return questionService.getQuestionsForQuiz(category, numQ);
	}

	@PostMapping("/getQuestions")
	@Operation(summary = "Domande (senza rightAnswer) per lista di id")
	public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(@RequestBody List<Integer> questionIds) {
		System.out.println("PORT = " + environment.getProperty("server.port"));
		return questionService.getQuestionsFromId(questionIds);
	}

	@PostMapping("/getScore")
	@Operation(summary = "Calcola punteggio da lista di Response")
	public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses) {
		return questionService.getScore(responses);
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
