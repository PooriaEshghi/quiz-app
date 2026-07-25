import axios from "axios";

/**
 * Autenticazione frontend — JWT (login locale + OAuth Google).
 *
 * Backend:
 *   POST /login              → { token }
 *   POST /oauth/google/callback → { token }
 *   GET  /whoami             → { username, roles }  (Bearer richiesto)
 *
 * Il token salvato è già nella forma "Bearer eyJ...".
 * Gli interceptor lo attaccano a ogni richiesta axios.
 */

const API_BASE = "http://localhost:8080";
const TOKEN_KEY = "auth_token";
const USER_KEY = "auth_user";

// ---------------------------------------------------------------------------
// Token e utente su localStorage
// ---------------------------------------------------------------------------

const getToken = () => localStorage.getItem(TOKEN_KEY);

const getUser = () => {
  const raw = localStorage.getItem(USER_KEY);
  return raw ? JSON.parse(raw) : null;
};

const isAuthenticated = () => Boolean(getToken());

const logout = () => {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
};

const extractErrorMessage = (error) => {
  const data = error?.response?.data;
  if (!data) {
    return error?.message || "Errore di rete (backend spento o CORS?)";
  }
  if (typeof data === "string") return data;
  if (data.error) return data.error;
  if (data.message) return data.message;
  return JSON.stringify(data);
};

const saveSession = async (rawToken) => {
  const token = rawToken.startsWith("Bearer ") ? rawToken : `Bearer ${rawToken}`;
  localStorage.setItem(TOKEN_KEY, token);
  const { data } = await axios.get(`${API_BASE}/whoami`);
  localStorage.setItem(USER_KEY, JSON.stringify(data));
  return data;
};

// ---------------------------------------------------------------------------
// Login locale (username / password → JWT)
// ---------------------------------------------------------------------------

const login = async (username, password) => {
  try {
    const { data } = await axios.post(`${API_BASE}/login`, { username, password });
    return await saveSession(data.token);
  } catch (error) {
    console.error("Login fallito:", extractErrorMessage(error));
    logout();
    return null;
  }
};

// ---------------------------------------------------------------------------
// OAuth Google
// ---------------------------------------------------------------------------

/** Avvia il redirect verso Google (passa dal backend che genera lo state). */
const startGoogleLogin = () => {
  window.location.href = `${API_BASE}/oauth/google/start`;
};

/**
 * Completa OAuth dopo il redirect su /oauth/callback?code=...&state=...
 * @returns {Promise<{username: string, roles: string[]} | null>}
 * @throws {Error} con messaggio leggibile dal backend (per la UI)
 */
const completeGoogleLogin = async (code, state) => {
  try {
    const { data } = await axios.post(`${API_BASE}/oauth/google/callback`, {
      code,
      state,
    });
    if (!data?.token) {
      throw new Error("Backend non ha restituito un token");
    }
    return await saveSession(data.token);
  } catch (error) {
    const message = extractErrorMessage(error);
    console.error("OAuth Google fallito:", message, error?.response?.status);
    logout();
    throw new Error(message);
  }
};

// ---------------------------------------------------------------------------
// Interceptor axios
// ---------------------------------------------------------------------------

let interceptorsReady = false;

const setupInterceptors = () => {
  if (interceptorsReady) return;
  interceptorsReady = true;

  axios.interceptors.request.use(
    (config) => {
      const token = getToken();
      if (token) {
        config.headers.Authorization = token;
      }
      return config;
    },
    (error) => Promise.reject(error)
  );

  axios.interceptors.response.use(
    (response) => response,
    (error) => {
      // Non fare logout automatico sulla callback OAuth: l'errore va mostrato in UI.
      const url = error?.config?.url || "";
      const isOAuthCallback = url.includes("/oauth/google/callback");
      if (error.response && error.response.status === 401 && !isOAuthCallback) {
        logout();
      }
      return Promise.reject(error);
    }
  );
};

export {
  login,
  logout,
  getToken,
  getUser,
  isAuthenticated,
  setupInterceptors,
  startGoogleLogin,
  completeGoogleLogin,
};

export default setupInterceptors;
