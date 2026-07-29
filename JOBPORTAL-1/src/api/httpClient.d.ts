import type { AxiosInstance } from "axios";

/**
 * Tipi per il client JS (ancora .js).
 * Nota: l'interceptor unwrap restituisce il payload, non AxiosResponse —
 * le API tipizzate in features/quiz castano esplicitamente il risultato.
 */
export const http: AxiosInstance;
export const quizHttp: AxiosInstance;
