import { quizHttp } from "../../../api/httpClient";
import type { Question } from "../types";

/**
 * API Question — backend quizapp `/question/**`
 * Payload già unwrapped da quizHttp (interceptor → solo data).
 */

type Id = number | string;

/** Helper: cast del payload unwrapped (AxiosInstance dichiara ancora AxiosResponse). */
const asData = <T>(promise: Promise<unknown>) => promise as Promise<T>;

export const fetchAllQuestions = (): Promise<Question[]> =>
  asData(quizHttp.get("/question/allQuestions"));

export const fetchQuestionsByCategory = (category: string): Promise<Question[]> =>
  asData(quizHttp.get(`/question/category/${encodeURIComponent(category)}`));

export const fetchQuestionById = (id: Id): Promise<Question> =>
  asData(quizHttp.get(`/question/${id}`));

export const addQuestion = (question: Omit<Question, "id"> | Question): Promise<Question> =>
  asData(quizHttp.post("/question/add", question));

export const deleteQuestion = (id: Id): Promise<void> =>
  asData(quizHttp.delete(`/question/${id}`));
