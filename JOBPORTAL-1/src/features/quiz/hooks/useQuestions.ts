import { useCallback, useEffect } from "react";
import { useAsync } from "../../../shared/hooks/useAsync";
import {
  fetchAllQuestions,
  fetchQuestionsByCategory,
} from "../api/questionsApi";
import type { Question } from "../types";

export interface UseQuestionsOptions {
  autoLoad?: boolean;
}

/**
 * Banca domande: elenco completo o filtrato per categoria.
 */
export function useQuestions({ autoLoad = true }: UseQuestionsOptions = {}) {
  const { data, error, loading, execute, setData, reset } = useAsync<Question[]>(
    []
  );

  const loadAll = useCallback(
    () => execute(() => fetchAllQuestions()),
    [execute]
  );

  const loadByCategory = useCallback(
    (category: string) =>
      execute(() =>
        category ? fetchQuestionsByCategory(category) : fetchAllQuestions()
      ),
    [execute]
  );

  useEffect(() => {
    if (autoLoad) {
      loadAll().catch(() => {
        /* error già in state */
      });
    }
  }, [autoLoad, loadAll]);

  return {
    questions: Array.isArray(data) ? data : [],
    error,
    loading,
    loadAll,
    loadByCategory,
    setQuestions: setData,
    reset,
  };
}
