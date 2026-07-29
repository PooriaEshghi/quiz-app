import { useCallback, useState } from "react";
import { getApiErrorMessage } from "../../../shared/utils/apiError";
import { fetchQuizQuestions, submitQuiz } from "../api/quizApi";
import type { AnswerMap, QuestionWrapper } from "../types";

/**
 * Sessione di gioco: carica domande (wrapper), risposte utente, submit → score.
 */
export function useQuizPlay() {
  const [quizId, setQuizId] = useState<number | null>(null);
  const [questions, setQuestions] = useState<QuestionWrapper[]>([]);
  const [answers, setAnswers] = useState<AnswerMap>({});
  const [score, setScore] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const start = useCallback(async (id: number) => {
    setLoading(true);
    setError(null);
    setScore(null);
    setAnswers({});
    try {
      const data = await fetchQuizQuestions(id);
      setQuizId(id);
      setQuestions(Array.isArray(data) ? data : []);
      return data;
    } catch (err) {
      // Errori async (Axios): gestiti in state, NON rilanciati.
      // L'Error Boundary non li cattura (solo errori di render).
      setError(getApiErrorMessage(err));
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  const selectAnswer = useCallback((questionId: number, optionText: string) => {
    setAnswers((prev) => ({ ...prev, [questionId]: optionText }));
  }, []);

  const submit = useCallback(async () => {
    if (quizId == null) {
      throw new Error("Nessun quiz avviato");
    }
    setLoading(true);
    setError(null);
    try {
      const responses = questions.map((q) => ({
        id: q.id,
        response: answers[q.id] ?? "",
      }));
      const result = await submitQuiz(quizId, responses);
      setScore(result);
      return result;
    } catch (err) {
      setError(getApiErrorMessage(err));
      return null;
    } finally {
      setLoading(false);
    }
  }, [quizId, questions, answers]);

  const reset = useCallback(() => {
    setQuizId(null);
    setQuestions([]);
    setAnswers({});
    setScore(null);
    setError(null);
    setLoading(false);
  }, []);

  const answeredCount = questions.filter((q) => answers[q.id]).length;
  const allAnswered =
    questions.length > 0 && answeredCount === questions.length;

  return {
    quizId,
    questions,
    answers,
    score,
    loading,
    error,
    answeredCount,
    allAnswered,
    start,
    selectAnswer,
    submit,
    reset,
  };
}
