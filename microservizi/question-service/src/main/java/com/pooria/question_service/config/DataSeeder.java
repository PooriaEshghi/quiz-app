package com.pooria.question_service.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.pooria.question_service.model.Question;
import com.pooria.question_service.repo.QuestionRepo;

/**
 * Seed di domande demo se la tabella è vuota (solo profile default/local).
 */
@Configuration
public class DataSeeder {

	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	@Bean
	@Profile("!test")
	CommandLineRunner seedQuestions(QuestionRepo questionRepo) {
		return args -> {
			if (questionRepo.count() > 0) {
				log.info("Question table already has {} rows — skip seed", questionRepo.count());
				return;
			}
			List<Question> seed = List.of(
					q("What is the size of int in Java?", "16 bit", "32 bit", "64 bit", "Depends on OS",
							"32 bit", "Easy", "Java"),
					q("Which keyword is used to inherit a class in Java?", "implement", "extends", "inherits",
							"super", "extends", "Easy", "Java"),
					q("Which collection does not allow duplicates?", "List", "Set", "Map", "Queue",
							"Set", "Easy", "Java"),
					q("What does JVM stand for?", "Java Virtual Machine", "Java Variable Method",
							"Just Virtual Memory", "Java Verified Module", "Java Virtual Machine", "Easy", "Java"),
					q("Which annotation marks a Spring REST controller?", "@Controller", "@RestController",
							"@Service", "@Component", "@RestController", "Medium", "Java"),
					q("What is a correct way to create a list in Python?", "list = {}", "list = []",
							"list = ()", "list = <>", "list = []", "Easy", "Python"),
					q("Which keyword defines a function in Python?", "func", "def", "function", "lambda",
							"def", "Easy", "Python"),
					q("What does SQL stand for?", "Structured Query Language", "Simple Query Language",
							"Sequential Query Logic", "Standard Question List", "Structured Query Language",
							"Easy", "SQL"),
					q("Which SQL clause filters rows?", "ORDER BY", "GROUP BY", "WHERE", "HAVING",
							"WHERE", "Easy", "SQL"),
					q("Primary key must be:", "Nullable and unique", "Not null and unique", "Only unique",
							"Only not null", "Not null and unique", "Medium", "SQL"));
			questionRepo.saveAll(seed);
			log.info("Seeded {} demo questions", seed.size());
		};
	}

	private static Question q(String title, String o1, String o2, String o3, String o4,
			String right, String level, String category) {
		Question question = new Question();
		question.setQuestionTitle(title);
		question.setOption1(o1);
		question.setOption2(o2);
		question.setOption3(o3);
		question.setOption4(o4);
		question.setRightAnswer(right);
		question.setDifficultyLevel(level);
		question.setCategory(category);
		return question;
	}
}
