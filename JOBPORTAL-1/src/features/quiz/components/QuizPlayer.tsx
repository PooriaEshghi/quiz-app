import { Box, Button, Typography, LinearProgress, Alert, Stack } from "@mui/material";
import QuestionCard from "./QuestionCard";
import type { AnswerMap, QuestionWrapper } from "../types";

export interface QuizPlayerProps {
  quizId: number | null;
  questions?: QuestionWrapper[];
  answers?: AnswerMap;
  loading?: boolean;
  error?: string | null;
  answeredCount: number;
  allAnswered: boolean;
  onSelect?: (questionId: number, value: string) => void;
  onSubmit?: () => void;
  onCancel?: () => void;
}

/** Sessione di gioco: elenco domande + invio risposte. */
const QuizPlayer = ({
  quizId,
  questions = [],
  answers = {},
  loading,
  error,
  answeredCount,
  allAnswered,
  onSelect,
  onSubmit,
  onCancel,
}: QuizPlayerProps) => {
  const total = questions.length;
  const progress = total ? (answeredCount / total) * 100 : 0;

  return (
    <Box>
      <Stack direction="row" alignItems="center" justifyContent="space-between" mb={2}>
        <Typography variant="h5">Quiz #{quizId}</Typography>
        <Button onClick={onCancel} disabled={loading}>
          Annulla
        </Button>
      </Stack>

      <Typography variant="body2" color="text.secondary" gutterBottom>
        Risposte: {answeredCount}/{total}
      </Typography>
      <LinearProgress
        variant="determinate"
        value={progress}
        sx={{ mb: 3, height: 8, borderRadius: 1 }}
      />

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      {loading && questions.length === 0 && (
        <Typography>Caricamento domande…</Typography>
      )}

      {questions.map((q, index) => (
        <Box key={q.id}>
          <Typography variant="caption" color="text.secondary">
            Domanda {index + 1}
          </Typography>
          <QuestionCard
            question={q}
            selected={answers[q.id] || ""}
            onSelect={(value) => onSelect?.(q.id, value)}
            readOnly={loading}
          />
        </Box>
      ))}

      <Button
        variant="contained"
        color="primary"
        size="large"
        disabled={loading || !allAnswered}
        onClick={onSubmit}
        fullWidth
        sx={{ mt: 1 }}
      >
        {loading ? "Invio…" : "Invia risposte"}
      </Button>
      {!allAnswered && total > 0 && (
        <Typography variant="caption" color="text.secondary" display="block" mt={1}>
          Rispondi a tutte le domande per inviare.
        </Typography>
      )}
    </Box>
  );
};

export default QuizPlayer;
