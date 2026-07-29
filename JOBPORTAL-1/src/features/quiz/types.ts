/**
 * Tipi dominio Quiz — allineati al backend quizapp (Java models).
 */

/** Domanda completa (banca domande; include rightAnswer). */
export interface Question {
  id: number;
  questionTitle: string;
  option1: string;
  option2: string;
  option3: string;
  option4: string;
  rightAnswer?: string;
  difficultyLevel?: string;
  category?: string;
}

/** Domanda esposta in gioco (senza rightAnswer). */
export interface QuestionWrapper {
  id: number;
  questionTitle: string;
  option1: string;
  option2: string;
  option3: string;
  option4: string;
  /** Opzionale se arriva da bank / mixed payloads */
  category?: string;
  difficultyLevel?: string;
}

/** Entity Quiz dal backend. */
export interface Quiz {
  id: number;
  title: string;
  questions?: Question[];
  /** Campo opzionale se il backend lo espone in futuro */
  questionsCount?: number;
}

/** Payload POST /quiz/submit/{id} */
export interface QuizResponse {
  id: number;
  response: string;
}

/** Form creazione quiz. */
export interface CreateQuizPayload {
  category: string;
  numQ: number;
  title: string;
}

export interface CreateQuizResult {
  id: number | null;
  message: string;
}

/** Viste shell QuizPage. */
export type QuizView = "hub" | "play" | "result";

/** Risposte utente: questionId → testo opzione. */
export type AnswerMap = Record<number, string>;
