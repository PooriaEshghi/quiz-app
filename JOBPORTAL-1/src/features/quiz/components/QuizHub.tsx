import { useState, useCallback } from "react";
import { Box, Stack, Divider, Alert } from "@mui/material";
import CreateQuizForm from "./CreateQuizForm";
import QuizListSuspense from "./QuizListSuspense";
import QuestionBankSuspense from "./QuestionBankSuspense";
import SuspenseBoundary from "../../../shared/components/SuspenseBoundary";
import ErrorBoundary from "../../../shared/components/ErrorBoundary";
import { createQuiz, parseCreatedQuizId } from "../api/quizApi";
import {
  invalidateQuestionsResource,
  invalidateQuizzesResource,
} from "../api/quizResources";
import { getApiErrorMessage } from "../../../shared/utils/apiError";
import type { CreateQuizPayload } from "../types";

export interface QuizHubProps {
  onPlay?: (quizId: number) => void;
}

/**
 * Hub sezione Quiz.
 * - Create: chiamata API classica (mutation)
 * - Lista + banca: data loading con React Suspense
 */
const QuizHub = ({ onPlay }: QuizHubProps) => {
  const [listKey, setListKey] = useState(0);
  const [bankKey, setBankKey] = useState(0);
  const [creating, setCreating] = useState(false);
  const [createError, setCreateError] = useState<string | null>(null);

  const bumpList = useCallback(() => {
    invalidateQuizzesResource();
    setListKey((k) => k + 1);
  }, []);

  const handleCreate = async (form: CreateQuizPayload) => {
    setCreating(true);
    setCreateError(null);
    try {
      const message = await createQuiz(form);
      const id = parseCreatedQuizId(message);
      bumpList();
      return { id, message };
    } catch (err) {
      const message = getApiErrorMessage(err);
      setCreateError(message);
      throw new Error(message);
    } finally {
      setCreating(false);
    }
  };

  return (
    <Stack spacing={3}>
      {createError && (
        <Alert severity="warning" onClose={() => setCreateError(null)}>
          {createError} — verifica che quizapp sia avviato su :8081.
        </Alert>
      )}

      <CreateQuizForm onCreate={handleCreate} loading={creating} />
      <Divider />

      {/* ErrorBoundary (errori fetch) + Suspense (pending) per sezione */}
      <ErrorBoundary
        title="Errore caricamento quiz"
        onReset={bumpList}
      >
        <SuspenseBoundary label="Caricamento quiz…">
          <QuizListSuspense
            key={listKey}
            listKey={listKey}
            onListKeyChange={setListKey}
            onPlay={onPlay}
          />
        </SuspenseBoundary>
      </ErrorBoundary>

      <Box>
        <ErrorBoundary
          title="Errore banca domande"
          onReset={() => {
            invalidateQuestionsResource();
            setBankKey((k) => k + 1);
          }}
        >
          <SuspenseBoundary label="Caricamento domande…">
            <QuestionBankSuspense
              key={bankKey}
              bankKey={bankKey}
              onBankKeyChange={setBankKey}
            />
          </SuspenseBoundary>
        </ErrorBoundary>
      </Box>
    </Stack>
  );
};

export default QuizHub;
