package com.pooria.quizapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pooria.quizapp.model.Question;
import com.pooria.quizapp.model.QuestionWrapper;
import com.pooria.quizapp.model.Quiz;
import com.pooria.quizapp.model.Response;
import com.pooria.quizapp.repo.QuestionRepo;
import com.pooria.quizapp.repo.QuizRepo;

@Service
public class QuizService {

	private final QuizRepo quizRepo;
	private final QuestionRepo questionRepo;

	public QuizService(QuizRepo quizRepo, QuestionRepo questionRepo) {
		this.quizRepo = quizRepo;
		this.questionRepo = questionRepo;
	}

	@Transactional
	public ResponseEntity<String> createQuiz(String category, int numQ, String title) {
		List<Question> questions = questionRepo.findRandomQuestionsByCategory(category, numQ);
		if (questions.isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Nessuna domanda per category='" + category + "'");
		}
		if (questions.size() < numQ) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Richieste " + numQ + " domande, trovate solo " + questions.size()
							+ " per category='" + category + "'");
		}

		Quiz quiz = new Quiz();
		quiz.setTitle(title);
		quiz.setQuestions(questions);
		quizRepo.save(quiz);
		return ResponseEntity.status(HttpStatus.CREATED).body("Quiz creato con id=" + quiz.getId());
	}

	@Transactional(readOnly = true)
	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {
		Optional<Quiz> quizOpt = quizRepo.findById(id);
		if (quizOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		List<QuestionWrapper> wrappers = new ArrayList<>();
		for (Question q : quizOpt.get().getQuestions()) {
			wrappers.add(new QuestionWrapper(
					q.getId(),
					q.getQuestionTitle(),
					q.getOption1(),
					q.getOption2(),
					q.getOption3(),
					q.getOption4()));
		}
		return ResponseEntity.ok(wrappers);
	}

	@Transactional(readOnly = true)
	public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {
		Optional<Quiz> quizOpt = quizRepo.findById(id);
		if (quizOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		List<Question> questions = quizOpt.get().getQuestions();
		int score = 0;
		int i = 0;
		for (Response response : responses) {
			if (i >= questions.size()) {
				break;
			}
			Question q = questions.get(i);
			// preferisci match per id domanda se presente
			if (response.getId() != null) {
				Optional<Question> byId = questions.stream()
						.filter(qq -> qq.getId().equals(response.getId()))
						.findFirst();
				if (byId.isPresent()) {
					q = byId.get();
				}
			}
			if (response.getResponse() != null
					&& response.getResponse().equalsIgnoreCase(q.getRightAnswer())) {
				score++;
			}
			i++;
		}
		return ResponseEntity.ok(score);
	}

	@Transactional(readOnly = true)
	public ResponseEntity<List<Quiz>> getAllQuizzes() {
		return ResponseEntity.ok(quizRepo.findAll());
	}
}
