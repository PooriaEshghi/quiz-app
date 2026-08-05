package com.pooria.quiz_service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.pooria.quiz_service.model.QuestionWrapper;
import com.pooria.quiz_service.model.Response;

/**
 * @deprecated Usa {@link com.pooria.quiz_service.feign.QuizInterface} (pattern Telusko).
 * Client duplicato: stesso target di {@code QuizInterface}. Lasciato solo per
 * compatibilità; non è più iniettato in {@code QuizService}.
 */
@Deprecated
@FeignClient(name = "question-service", path = "/question")
public interface QuestionClient {

	/** Id di N domande casuali per categoria. */
	@GetMapping("/generate")
	List<Integer> getQuestionsForQuiz(@RequestParam String category, @RequestParam int numQ);

	/** Domande senza rightAnswer, per lista di id. */
	@PostMapping("/getQuestions")
	List<QuestionWrapper> getQuestionsFromId(@RequestBody List<Integer> questionIds);

	/** Punteggio calcolato da question-service, unico proprietario di rightAnswer. */
	@PostMapping("/getScore")
	Integer getScore(@RequestBody List<Response> responses);
}
