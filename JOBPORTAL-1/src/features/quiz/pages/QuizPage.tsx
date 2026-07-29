import { useState, useCallback } from "react";
import {
  Alert,
  Box,
  Container,
  Typography,
  Breadcrumbs,
  Link as MuiLink,
} from "@mui/material";
import { Link } from "react-router-dom";
import { QUIZ_VIEWS } from "../constants";
import QuizHub from "../components/QuizHub";
import QuizPlayer from "../components/QuizPlayer";
import QuizResult from "../components/QuizResult";
import { useQuizPlay } from "../hooks/useQuizPlay";
import type { QuizView } from "../types";

/**
 * Shell della sezione Quiz: hub → play → result.
 */
const QuizPage = () => {
  const [view, setView] = useState<QuizView>(QUIZ_VIEWS.HUB);
  const {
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
  } = useQuizPlay();

  const handlePlay = useCallback(
    async (id: number) => {
      const data = await start(id);
      // solo se la fetch ha successo entriamo in play
      if (data) {
        setView(QUIZ_VIEWS.PLAY);
      }
    },
    [start]
  );

  const handleSubmit = useCallback(async () => {
    const result = await submit();
    if (result != null) {
      setView(QUIZ_VIEWS.RESULT);
    }
  }, [submit]);

  const handleBackToHub = useCallback(() => {
    reset();
    setView(QUIZ_VIEWS.HUB);
  }, [reset]);

  const handleRetry = useCallback(async () => {
    if (quizId == null) return;
    await start(quizId);
    setView(QUIZ_VIEWS.PLAY);
  }, [start, quizId]);

  return (
    <Container maxWidth="md" sx={{ py: 3 }}>
      <Breadcrumbs sx={{ mb: 2 }}>
        <MuiLink component={Link} to="/" underline="hover" color="inherit">
          Home
        </MuiLink>
        <Typography color="text.primary">Quiz</Typography>
      </Breadcrumbs>

      <Typography variant="h4" gutterBottom fontWeight={700}>
        Sezione Quiz
      </Typography>
      <Typography variant="body2" color="text.secondary" mb={3}>
        Backend quizapp · porta 8081 · categorie Java / Python / SQL
      </Typography>

      <Box>
        {/* Errori API async (Axios): non passano dall'Error Boundary */}
        {view === QUIZ_VIEWS.HUB && error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {view === QUIZ_VIEWS.HUB && <QuizHub onPlay={handlePlay} />}

        {view === QUIZ_VIEWS.PLAY && (
          <QuizPlayer
            quizId={quizId}
            questions={questions}
            answers={answers}
            loading={loading}
            error={error}
            answeredCount={answeredCount}
            allAnswered={allAnswered}
            onSelect={selectAnswer}
            onSubmit={handleSubmit}
            onCancel={handleBackToHub}
          />
        )}

        {view === QUIZ_VIEWS.RESULT && (
          <QuizResult
            score={score ?? 0}
            total={questions.length}
            onBackToHub={handleBackToHub}
            onRetry={handleRetry}
          />
        )}
      </Box>
    </Container>
  );
};

export default QuizPage;
