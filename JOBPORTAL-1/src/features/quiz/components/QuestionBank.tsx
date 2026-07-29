import type { ChangeEvent } from "react";
import {
  Box,
  Typography,
  MenuItem,
  TextField,
  CircularProgress,
  Alert,
  Chip,
  Stack,
  Paper,
} from "@mui/material";
import { QUIZ_CATEGORIES } from "../constants";
import { useQuestions } from "../hooks/useQuestions";

/**
 * Banca domande (solo lettura / filtro).
 */
const QuestionBank = () => {
  const { questions, loading, error, loadByCategory, loadAll } = useQuestions({
    autoLoad: true,
  });

  const handleFilter = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const value = e.target.value;
    if (!value) {
      loadAll().catch(() => {});
    } else {
      loadByCategory(value).catch(() => {});
    }
  };

  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Box display="flex" alignItems="center" gap={2} mb={2} flexWrap="wrap">
        <Typography variant="h6" sx={{ flexGrow: 1 }}>
          Banca domande
        </Typography>
        <TextField
          select
          label="Categoria"
          size="small"
          defaultValue=""
          onChange={handleFilter}
          sx={{ minWidth: 160 }}
        >
          <MenuItem value="">Tutte</MenuItem>
          {QUIZ_CATEGORIES.map((c) => (
            <MenuItem key={c} value={c}>
              {c}
            </MenuItem>
          ))}
        </TextField>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      {loading && (
        <Box display="flex" justifyContent="center" py={3}>
          <CircularProgress size={28} />
        </Box>
      )}

      {!loading && (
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
      )}
    </Paper>
  );
};

export default QuestionBank;
