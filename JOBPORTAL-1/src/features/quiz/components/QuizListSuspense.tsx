import QuizList from "./QuizList";
import {
  getQuizzesResource,
  invalidateQuizzesResource,
} from "../api/quizResources";

export interface QuizListSuspenseProps {
  onPlay?: (id: number) => void;
  /** Chiave esterna per forzare re-mount dopo invalidate (da QuizHub). */
  listKey?: number;
  onListKeyChange?: (next: number) => void;
}

/**
 * Lista quiz che legge dati via Suspense (resource.read()).
 * Deve essere montata dentro <SuspenseBoundary> + ErrorBoundary.
 */
const QuizListSuspense = ({
  onPlay,
  listKey = 0,
  onListKeyChange,
}: QuizListSuspenseProps) => {
  // Suspende il render finché la promise non risolve
  const quizzes = getQuizzesResource().read();

  const handleRefresh = () => {
    invalidateQuizzesResource();
    onListKeyChange?.(listKey + 1);
  };

  return (
    <QuizList
      quizzes={quizzes}
      loading={false}
      error={null}
      onPlay={onPlay}
      onRefresh={handleRefresh}
    />
  );
};

export default QuizListSuspense;
