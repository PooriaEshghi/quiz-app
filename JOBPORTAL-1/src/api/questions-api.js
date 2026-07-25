import axios from "axios";
import { withData } from "./translator";

const baseUrl = "http://localhost:8081";

/**
 * Carica tutte le domande del quiz.
 * @returns {Promise<Object[]>} array di domande (solo payload, non envelope Axios)
 */
export const getQuiz = async () => {
  return withData(axios.get(`${baseUrl}/question/allQuestions`));
};
