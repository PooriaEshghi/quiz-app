import {
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  Button,
  Typography,
  Paper,
  CircularProgress,
  Box,
  Alert,
} from "@mui/material";
import type { Quiz } from "../types";

export interface QuizListProps {
  quizzes?: Quiz[];
  loading?: boolean;
  error?: string | null;
  onPlay?: (id: number) => void;
  onRefresh?: () => void;
}

/** Elenco quiz creati con azione "Gioca". */
const QuizList = ({
  quizzes = [],
  loading,
  error,
  onPlay,
  onRefresh,
}: QuizListProps) => {
  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Box display="flex" alignItems="center" justifyContent="space-between" mb={1}>
        <Typography variant="h6">Quiz disponibili</Typography>
        <Button size="small" onClick={onRefresh} disabled={loading}>
          Aggiorna
        </Button>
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

      {!loading && quizzes.length === 0 && (
        <Typography color="text.secondary">
          Nessun quiz. Creane uno con il form sopra.
        </Typography>
      )}

      <List dense>
        {quizzes.map((quiz) => {
          const count = quiz.questions?.length ?? quiz.questionsCount ?? "—";
          return (
            <ListItem key={quiz.id} divider>
              <ListItemText
                primary={quiz.title || `Quiz #${quiz.id}`}
                secondary={`id=${quiz.id} · ${count} domande`}
              />
              <ListItemSecondaryAction>
                <Button
                  variant="contained"
                  color="success"
                  size="small"
                  onClick={() => onPlay?.(quiz.id)}
                >
                  Gioca
                </Button>
              </ListItemSecondaryAction>
            </ListItem>
          );
        })}
      </List>
    </Paper>
  );
};

export default QuizList;
