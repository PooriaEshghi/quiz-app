import { createContext, useContext, useEffect, useState } from "react";
import * as authApi from "../api/auth";

/**
 * Contesto di autenticazione GLOBALE.
 *
 * Invece di importare login/logout e leggere il token in ogni componente,
 * lo stato dell'utente vive qui una volta sola. Ogni componente vi accede
 * con lo hook useAuth() — niente prop-drilling, niente chiamate ripetute.
 *
 * Uso:
 *   1) avvolgi l'app:  <AuthProvider><App /></AuthProvider>   (in index.js)
 *   2) in un componente:  const { user, login, logout, isAuthenticated } = useAuth();
 */

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  // Stato iniziale letto da localStorage, così un refresh non "slogga" l'utente.
  const [user, setUser] = useState(() => authApi.getUser());

  // Registra gli interceptor axios UNA volta, all'avvio dell'app.
  // (setupInterceptors è già idempotente, ma il montaggio del provider è
  //  comunque il punto giusto e unico dove attivarli.)
  useEffect(() => {
    authApi.setupInterceptors();
  }, []);

  // login: delega al livello api, poi aggiorna lo stato React.
  const login = async (username, password) => {
    const loggedUser = await authApi.login(username, password);
    setUser(loggedUser); // {username, roles} oppure null
    return loggedUser;
  };

  const startGoogleLogin = () => {
    authApi.startGoogleLogin();
  };

  const completeGoogleLogin = async (code, state) => {
    const loggedUser = await authApi.completeGoogleLogin(code, state);
    setUser(loggedUser);
    return loggedUser;
  };

  // logout: pulisce storage + stato.
  const logout = () => {
    authApi.logout();
    setUser(null);
  };

  // Helper comodo per i ruoli (es. mostrare il DELETE solo agli admin).
  const hasRole = (role) => Boolean(user?.roles?.includes(role));

  const value = {
    user,
    isAuthenticated: Boolean(user),
    login,
    logout,
    hasRole,
    startGoogleLogin,
    completeGoogleLogin,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

/**
 * Hook per consumare il contesto. Lancia un errore se usato fuori dal
 * provider: aiuta a individuare subito un AuthProvider dimenticato.
 */
export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (ctx === null) {
    throw new Error("useAuth deve essere usato dentro <AuthProvider>");
  }
  return ctx;
};

export default AuthContext;
