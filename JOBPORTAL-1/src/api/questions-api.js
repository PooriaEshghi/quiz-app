/**
 * @deprecated Prefer import da `features/quiz`.
 * Re-export di compatibilità.
 */
export {
  fetchAllQuestions as getQuiz,
  fetchAllQuestions,
  fetchQuestionsByCategory,
  fetchQuestionById,
  addQuestion,
  deleteQuestion,
} from "../features/quiz/api/questionsApi";
