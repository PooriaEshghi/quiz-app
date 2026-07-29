import { quizHttp } from "../../../api/httpClient";
import type {
  CreateQuizPayload,
  QuestionWrapper,
  Quiz,
  QuizResponse,
} from "../types";

type Id = number | string;

const asData = <T>(promise: Promise<unknown>) => promise as Promise<T>;

/**
 * Crea un quiz con N domande casuali per categoria.
 * Backend: POST /quiz/create?category&numQ&title → stringa es. "Quiz creato con id=3"
 */
export const createQuiz = ({
  category,
  numQ,
  title,
}: CreateQuizPayload): Promise<string> =>
  asData(
    quizHttp.post("/quiz/create", null, {
      params: { category, numQ, title },
    })
  );

/** Domande del quiz senza rightAnswer. */
export const fetchQuizQuestions = (id: Id): Promise<QuestionWrapper[]> =>
  asData(quizHttp.get(`/quiz/get/${id}`));

/** Invia risposte e ottiene il punteggio. */
export const submitQuiz = (
  id: Id,
  responses: QuizResponse[]
): Promise<number> => asData(quizHttp.post(`/quiz/submit/${id}`, responses));

/** Elenco quiz creati. */
export const fetchAllQuizzes = (): Promise<Quiz[]> =>
  asData(quizHttp.get("/quiz/all"));

/** Estrae l'id numerico dal messaggio di createQuiz. */
export const parseCreatedQuizId = (message: unknown): number | null => {
  if (typeof message !== "string") return null;
  const match = message.match(/id\s*=\s*(\d+)/i);
  return match ? Number(match[1]) : null;
};
