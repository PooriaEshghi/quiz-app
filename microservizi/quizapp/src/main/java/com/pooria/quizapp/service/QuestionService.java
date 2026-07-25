package com.pooria.quizapp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.pooria.quizapp.model.Question;
import com.pooria.quizapp.repo.QuestionRepo;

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
}
