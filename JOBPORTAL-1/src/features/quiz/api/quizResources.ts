import { createResourceCache } from "../../../shared/suspense/resourceCache";
import { fetchAllQuestions } from "./questionsApi";
import { fetchAllQuizzes, fetchQuizQuestions } from "./quizApi";
import type { Question, QuestionWrapper, Quiz } from "../types";

/**
 * Resource Suspense per il dominio Quiz.
 * Cache in-memory: invalidate* dopo create/delete o refresh manuale.
 */

const cache = createResourceCache();

const KEYS = {
  quizzes: "quiz:all",
  questions: "question:all",
  quizQuestions: (id: number | string) => `quiz:questions:${id}`,
} as const;

/** Resource elenco quiz — .read() sotto <Suspense>. */
export function getQuizzesResource() {
  return cache.get(KEYS.quizzes, () => fetchAllQuizzes()) as {
    read: () => Quiz[];
  };
}

/** Resource banca domande. */
export function getQuestionsResource() {
  return cache.get(KEYS.questions, () => fetchAllQuestions()) as {
    read: () => Question[];
  };
}

/** Resource domande di un quiz (play). */
export function getQuizQuestionsResource(id: number | string) {
  return cache.get(KEYS.quizQuestions(id), () => fetchQuizQuestions(id)) as {
    read: () => QuestionWrapper[];
  };
}

export function invalidateQuizzesResource() {
  cache.invalidate(KEYS.quizzes);
}

export function invalidateQuestionsResource() {
  cache.invalidate(KEYS.questions);
}

export function invalidateQuizQuestionsResource(id?: number | string) {
  if (id === undefined) {
    // non abbiamo prefisso scan: clear solo se serve tutto
    cache.clear();
    return;
  }
  cache.invalidate(KEYS.quizQuestions(id));
}

/** Invalida tutta la cache quiz (es. logout / cambio ambiente). */
export function invalidateAllQuizResources() {
  cache.clear();
}
