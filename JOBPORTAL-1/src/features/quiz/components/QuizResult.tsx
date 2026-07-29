import { Button, Typography, Paper, Stack } from "@mui/material";

export interface QuizResultProps {
  score: number;
  total: number;
  onBackToHub: () => void;
  onRetry?: () => void;
}

/** Schermata punteggio dopo submit. */
const QuizResult = ({ score, total, onBackToHub, onRetry }: QuizResultProps) => {
  const safeTotal = total || 0;
  const pct = safeTotal ? Math.round((score / safeTotal) * 100) : 0;

  return (
    <Paper
      variant="outlined"
      sx={{ p: 4, textAlign: "center", maxWidth: 480, mx: "auto" }}
    >
      <Typography variant="h4" gutterBottom>
        Risultato
      </Typography>
      <Typography variant="h2" color="primary" fontWeight={700}>
        {score}/{safeTotal}
      </Typography>
      <Typography variant="body1" color="text.secondary" mb={3}>
        {pct}% di risposte corrette
      </Typography>
      <Stack direction="row" spacing={2} justifyContent="center">
        {onRetry && (
          <Button variant="outlined" onClick={onRetry}>
            Ripeti
          </Button>
        )}
        <Button variant="contained" onClick={onBackToHub}>
          Torna ai quiz
        </Button>
      </Stack>
    </Paper>
  );
};

export default QuizResult;
