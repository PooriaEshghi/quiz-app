import type { CreateQuizPayload, QuizView } from "./types";

/** Categorie allineate al seed del backend quizapp. */
export const QUIZ_CATEGORIES = ["Java", "Python", "SQL"] as const;

export type QuizCategory = (typeof QUIZ_CATEGORIES)[number];

/** Default form creazione quiz. */
export const DEFAULT_CREATE_QUIZ: CreateQuizPayload = {
  category: "Java",
  numQ: 5,
  title: "Quiz demo",
};

/** Viste interne della sezione Quiz (page shell). */
export const QUIZ_VIEWS = {
  HUB: "hub",
  PLAY: "play",
  RESULT: "result",
} as const satisfies Record<string, QuizView>;
