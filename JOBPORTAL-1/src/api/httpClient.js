import axios from "axios";
import { API } from "../config/env";
import { translateResponse } from "./translator";

export const http = axios.create({ baseURL: API.main, timeout: 30000 });
export const quizHttp = axios.create({ baseURL: API.quiz, timeout: 30000 });

// request: Authorization (una volta sola)
// response success: return translateResponse(response)  → solo data
// response error: 401 → logout, messaggi normalizzati