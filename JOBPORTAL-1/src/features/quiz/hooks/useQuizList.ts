import { useCallback, useEffect } from "react";
import { useAsync } from "../../../shared/hooks/useAsync";
import { createQuiz, fetchAllQuizzes, parseCreatedQuizId } from "../api/quizApi";
import type { CreateQuizPayload, CreateQuizResult, Quiz } from "../types";

export interface UseQuizListOptions {
  autoLoad?: boolean;
}

/**
 * Elenco quiz creati + creazione nuovo quiz.
 */
export function useQuizList({ autoLoad = true }: UseQuizListOptions = {}) {
  const { data, error, loading, execute, setData } = useAsync<Quiz[]>([]);

  const loadQuizzes = useCallback(
    () => execute(() => fetchAllQuizzes()),
    [execute]
  );

  const create = useCallback(
    async (payload: CreateQuizPayload): Promise<CreateQuizResult> => {
      const message = await createQuiz(payload);
      const id = parseCreatedQuizId(message);
      await loadQuizzes();
      return { id, message };
    },
    [loadQuizzes]
  );

  useEffect(() => {
    if (autoLoad) {
      loadQuizzes().catch(() => {});
    }
  }, [autoLoad, loadQuizzes]);

  return {
    quizzes: Array.isArray(data) ? data : [],
    error,
    loading,
    loadQuizzes,
    create,
    setQuizzes: setData,
  };
}
