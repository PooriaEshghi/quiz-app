package com.pooria.quiz_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pooria.quiz_service.model.Quiz;

public interface QuizRepo extends JpaRepository<Quiz, Integer> {
}
