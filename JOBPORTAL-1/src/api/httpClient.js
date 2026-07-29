import axios from "axios";
import { API } from "../config/env";
import { translateResponse } from "./translator";

/**
 * Client HTTP per i backend del monorepo.
 * - http     → spring-boot-rest (:8080)
 * - quizHttp → quizapp (:8081)
 *
 * Response success: solo payload (translateResponse), non l'envelope Axios.
 */
export const http = axios.create({ baseURL: API.main, timeout: 30000 });
export const quizHttp = axios.create({ baseURL: API.quiz, timeout: 30000 });

const attachPayloadTranslator = (client) => {
  client.interceptors.response.use(
    (response) => translateResponse(response),
    (error) => Promise.reject(error)
  );
};

attachPayloadTranslator(http);
attachPayloadTranslator(quizHttp);
