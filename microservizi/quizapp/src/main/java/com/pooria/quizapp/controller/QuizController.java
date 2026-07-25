package com.pooria.quizapp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pooria.quizapp.model.QuestionWrapper;
import com.pooria.quizapp.model.Quiz;
import com.pooria.quizapp.model.Response;
import com.pooria.quizapp.service.QuizService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/quiz")
@Tag(name = "Quiz", description = "Creazione quiz, domande per il client e calcolo punteggio")
public class QuizController {

	private final QuizService quizService;

	public QuizController(QuizService quizService) {
		this.quizService = quizService;
	}

	@PostMapping("/create")
	@Operation(summary = "Crea un quiz estraendo N domande casuali per categoria")
	public ResponseEntity<String> createQuiz(
			@RequestParam String category,
			@RequestParam int numQ,
			@RequestParam String title) {
		return quizService.createQuiz(category, numQ, title);
	}

	@GetMapping("/get/{id}")
	@Operation(summary = "Domande del quiz (senza risposta corretta)")
	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(@PathVariable Integer id) {
		return quizService.getQuizQuestions(id);
	}

	@PostMapping("/submit/{id}")
	@Operation(summary = "Invia le risposte e ottiene il punteggio")
	public ResponseEntity<Integer> submitQuiz(
			@PathVariable Integer id,
			@RequestBody List<Response> responses) {
		return quizService.calculateResult(id, responses);
	}

	@GetMapping("/all")
	@Operation(summary = "Elenco quiz creati")
	public ResponseEntity<List<Quiz>> getAllQuizzes() {
		return quizService.getAllQuizzes();
	}
}
