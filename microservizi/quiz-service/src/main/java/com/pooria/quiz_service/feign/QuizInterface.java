package com.pooria.quiz_service.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.pooria.quiz_service.model.QuestionWrapper;
import com.pooria.quiz_service.model.Response;

/**
 * Feign verso question-service (come Telusko {@code QuizInterface}).
 * <p>
 * Eureka registra il nome in maiuscolo ({@code QUESTION-SERVICE}).
 * I nomi dei query param ({@code category}, {@code numQ}) devono coincidere
 * con {@code QuestionController} locale — nel tutorial Telusko sono
 * {@code categoryName}/{@code numQuestions}.
 */
@FeignClient("QUESTION-SERVICE")
public interface QuizInterface {

	@GetMapping("question/generate")
	ResponseEntity<List<Integer>> getQuestionsForQuiz(
			@RequestParam String category,
			@RequestParam int numQ);

	@PostMapping("question/getQuestions")
	ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(@RequestBody List<Integer> questionIds);

	@PostMapping("question/getScore")
	ResponseEntity<Integer> getScore(@RequestBody List<Response> responses);
}
