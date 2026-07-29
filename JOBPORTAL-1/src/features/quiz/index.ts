/**
 * Feature Quiz — API pubblica della sezione (TypeScript).
 *
 * Struttura:
 *   features/quiz/
 *     types.ts      modelli dominio
 *     api/          questionsApi, quizApi
 *     hooks/        useQuestions, useQuizList, useQuizPlay
 *     components/   UI presentational + hub
 *     pages/        QuizPage (shell hub → play → result)
 *     constants.ts
 */

export { default as QuizPage } from "./pages/QuizPage";

export * from "./api/questionsApi";
export * from "./api/quizApi";
export * from "./api/quizResources";
export * from "./constants";
export * from "./types";

export { useQuestions } from "./hooks/useQuestions";
export { useQuizList } from "./hooks/useQuizList";
export { useQuizPlay } from "./hooks/useQuizPlay";

export { default as QuizHub } from "./components/QuizHub";
export { default as QuizList } from "./components/QuizList";
export { default as QuizListSuspense } from "./components/QuizListSuspense";
export { default as CreateQuizForm } from "./components/CreateQuizForm";
export { default as QuestionBank } from "./components/QuestionBank";
export { default as QuestionBankSuspense } from "./components/QuestionBankSuspense";
export { default as QuestionCard } from "./components/QuestionCard";
export { default as QuizPlayer } from "./components/QuizPlayer";
export { default as QuizResult } from "./components/QuizResult";
