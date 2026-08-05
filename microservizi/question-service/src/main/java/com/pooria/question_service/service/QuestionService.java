package com.pooria.question_service.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.pooria.question_service.model.Question;
import com.pooria.question_service.model.QuestionWrapper;
import com.pooria.question_service.model.Response;
import com.pooria.question_service.repo.QuestionRepo;

@Service
public class QuestionService {

	private final QuestionRepo questionRepo;

	public QuestionService(QuestionRepo questionRepo) {
		this.questionRepo = questionRepo;
	}

	public ResponseEntity<List<Question>> getAllQuestions() {
		return ResponseEntity.ok(questionRepo.findAll());
	}

	public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
		return ResponseEntity.ok(questionRepo.findByCategoryIgnoreCase(category));
	}

	public ResponseEntity<Question> addQuestion(Question question) {
		Question saved = questionRepo.save(question);
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	public ResponseEntity<Question> getQuestion(Integer id) {
		Optional<Question> opt = questionRepo.findById(id);
		return opt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	public ResponseEntity<Void> deleteQuestion(Integer id) {
		if (!questionRepo.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		questionRepo.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	/**
	 * Restituisce gli id di N domande casuali per categoria (per quiz-service).
	 */
	public ResponseEntity<List<Integer>> getQuestionsForQuiz(String category, int numQ) {
		if (numQ <= 0) {
			return ResponseEntity.badRequest().build();
		}
		List<Question> questions = questionRepo.findRandomQuestionsByCategory(category, numQ);
		if (questions.isEmpty()) {
			return ResponseEntity.badRequest().build();
		}
		List<Integer> ids = questions.stream().map(Question::getId).toList();
		return ResponseEntity.ok(ids);
	}

	/**
	 * Domande (senza rightAnswer) per una lista di id.
	 */
	public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(List<Integer> questionIds) {
		if (questionIds == null || questionIds.isEmpty()) {
			return ResponseEntity.ok(List.of());
		}
		List<Question> found = questionRepo.findAllById(questionIds);
		Map<Integer, Question> byId = found.stream()
				.collect(Collectors.toMap(Question::getId, Function.identity()));

		List<QuestionWrapper> wrappers = new ArrayList<>();
		for (Integer id : questionIds) {
			Question q = byId.get(id);
			if (q != null) {
				wrappers.add(new QuestionWrapper(
						q.getId(),
						q.getQuestionTitle(),
						q.getOption1(),
						q.getOption2(),
						q.getOption3(),
						q.getOption4()));
			}
		}
		return ResponseEntity.ok(wrappers);
	}

	/**
	 * Calcola il punteggio confrontando le risposte con rightAnswer.
	 */
	public ResponseEntity<Integer> getScore(List<Response> responses) {
		if (responses == null || responses.isEmpty()) {
			return ResponseEntity.ok(0);
		}

		List<Integer> ids = responses.stream()
				.map(Response::getId)
				.filter(id -> id != null)
				.toList();
		Map<Integer, Question> byId = questionRepo.findAllById(ids).stream()
				.collect(Collectors.toMap(Question::getId, Function.identity()));

		int score = 0;
		for (Response response : responses) {
			if (response.getId() == null || response.getResponse() == null) {
				continue;
			}
			Question q = byId.get(response.getId());
			if (q != null && response.getResponse().equalsIgnoreCase(q.getRightAnswer())) {
				score++;
			}
		}
		return ResponseEntity.ok(score);
	}
}
