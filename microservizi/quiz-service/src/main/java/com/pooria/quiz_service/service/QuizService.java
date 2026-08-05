package com.pooria.quiz_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pooria.quiz_service.feign.QuizInterface;
import com.pooria.quiz_service.model.QuestionWrapper;
import com.pooria.quiz_service.model.Quiz;
import com.pooria.quiz_service.model.Response;
import com.pooria.quiz_service.repo.QuizRepo;

/**
 * Allineato al pattern Telusko MicroserviceTutorials (quiz-service):
 * <ul>
 *   <li>create: Feign → question/generate → salva solo gli id</li>
 *   <li>get: Feign → question/getQuestions</li>
 *   <li>submit: Feign → question/getScore</li>
 * </ul>
 *
 * @see <a href="https://github.com/navinreddy20/MicroserviceTutorials/blob/main/quiz-service/src/main/java/com/telusko/quizservice/service/QuizService.java">Telusko QuizService</a>
 */
@Service
public class QuizService {

	private final QuizRepo quizRepo;
	private final QuizInterface quizInterface;

	public QuizService(QuizRepo quizRepo, QuizInterface quizInterface) {
		this.quizRepo = quizRepo;
		this.quizInterface = quizInterface;
	}

	/**
	 * Come Telusko: genera id via question-service, salva title + questionIds.
	 */
	public ResponseEntity<String> createQuiz(String category, int numQ, String title) {
		List<Integer> questions = quizInterface.getQuestionsForQuiz(category, numQ).getBody();
		if (questions == null || questions.isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Nessuna domanda generata per category='" + category + "', numQ=" + numQ);
		}

		Quiz quiz = new Quiz();
		quiz.setTitle(title);
		quiz.setQuestionIds(questions);
		quizRepo.save(quiz);

		return new ResponseEntity<>("Success", HttpStatus.CREATED);
	}

	/**
	 * Come Telusko: legge id dal DB locale, chiede i wrapper a question-service.
	 */
	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {
		Quiz quiz = quizRepo.findById(id).get();
		List<Integer> questionIds = quiz.getQuestionIds();
		ResponseEntity<List<QuestionWrapper>> questions = quizInterface.getQuestionsFromId(questionIds);
		return questions;
	}

	/**
	 * Come Telusko: il punteggio lo calcola question-service (owner di rightAnswer).
	 */
	public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {

		ResponseEntity<Integer> score = quizInterface.getScore(responses);
		return score;
	}

	@Transactional(readOnly = true)
	public ResponseEntity<List<Quiz>> getAllQuizzes() {
		return ResponseEntity.ok(quizRepo.findAll());
	}
}
