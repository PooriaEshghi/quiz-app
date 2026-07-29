import {
  Box,
  Typography,
  Chip,
  Stack,
  Paper,
  Button,
} from "@mui/material";
import {
  getQuestionsResource,
  invalidateQuestionsResource,
} from "../api/quizResources";

export interface QuestionBankSuspenseProps {
  bankKey?: number;
  onBankKeyChange?: (next: number) => void;
}

/**
 * Banca domande con data loading Suspense.
 */
const QuestionBankSuspense = ({
  bankKey = 0,
  onBankKeyChange,
}: QuestionBankSuspenseProps) => {
  const questions = getQuestionsResource().read();

  const handleRefresh = () => {
    invalidateQuestionsResource();
    onBankKeyChange?.(bankKey + 1);
  };

  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Box display="flex" alignItems="center" gap={2} mb={2} flexWrap="wrap">
        <Typography variant="h6" sx={{ flexGrow: 1 }}>
          Banca domande
        </Typography>
        <Button size="small" onClick={handleRefresh}>
          Aggiorna
        </Button>
      </Box>

      <Stack spacing={1}>
        {questions.map((q) => (
          <Box
            key={q.id}
            sx={{
              p: 1.5,
              borderRadius: 1,
              bgcolor: "action.hover",
            }}
          >
            <Typography variant="body2" fontWeight={600}>
              {q.questionTitle}
            </Typography>
            <Stack direction="row" spacing={1} mt={0.5}>
              {q.category && <Chip size="small" label={q.category} />}
              {q.difficultyLevel && (
                <Chip size="small" variant="outlined" label={q.difficultyLevel} />
              )}
            </Stack>
          </Box>
        ))}
        {questions.length === 0 && (
          <Typography color="text.secondary">Nessuna domanda trovata.</Typography>
        )}
      </Stack>
    </Paper>
  );
};

export default QuestionBankSuspense;
