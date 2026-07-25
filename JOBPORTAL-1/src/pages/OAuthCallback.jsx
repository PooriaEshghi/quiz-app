import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

/**
 * Promise cache a livello di modulo: con React StrictMode il componente
 * viene montato due volte; code/state OAuth sono monouso, quindi la seconda
 * chiamata HTTP fallirebbe. Una sola Promise condivisa risolve entrambi i mount.
 */
const oauthAttempts = new Map();

const OAuthCallback = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { completeGoogleLogin } = useAuth();
  const [error, setError] = useState("");

  useEffect(() => {
    const code = searchParams.get("code");
    const state = searchParams.get("state");
    const oauthError = searchParams.get("error");

    if (oauthError) {
      setError(`Google ha rifiutato il login: ${oauthError}`);
      return;
    }
    if (!code || !state) {
      setError("Parametri OAuth mancanti (code/state).");
      return;
    }

    const key = `${state}|${code}`;
    if (!oauthAttempts.has(key)) {
      oauthAttempts.set(
        key,
        completeGoogleLogin(code, state).finally(() => {
          // Lascia il risultato in cache brevemente; non rifare la POST.
        })
      );
    }

    let cancelled = false;
    oauthAttempts
      .get(key)
      .then((user) => {
        if (cancelled) return;
        if (user) {
          navigate("/", { replace: true });
        } else {
          setError("Login Google fallito senza dettagli.");
        }
      })
      .catch((e) => {
        if (cancelled) return;
        setError(e?.message || "Login Google fallito. Controlla backend e redirect URI.");
      });

    return () => {
      cancelled = true;
    };
  }, [searchParams, completeGoogleLogin, navigate]);

  return (
    <div style={{ padding: "2rem", textAlign: "center", maxWidth: 640, margin: "0 auto" }}>
      <h1>Accesso con Google…</h1>
      {error ? (
        <>
          <p style={{ color: "crimson", whiteSpace: "pre-wrap", textAlign: "left" }}>
            {error}
          </p>
          <p style={{ fontSize: "0.9rem", color: "#555" }}>
            Suggerimento: riavvia il backend con il codice OAuth aggiornato, poi clicca
            di nuovo “Continua con Google” (non ricaricare questa pagina).
          </p>
          <button type="button" onClick={() => navigate("/auth")}>
            Torna al login
          </button>
        </>
      ) : (
        <p>Completamento autenticazione in corso…</p>
      )}
    </div>
  );
};

export default OAuthCallback;
