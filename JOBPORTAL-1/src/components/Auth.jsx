import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const Auth = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();
  const { login, startGoogleLogin } = useAuth();

  const handleSubmit = async () => {
    const user = await login(username, password);
    if (user) {
      navigate("/");
    } else {
      setError("Credenziali errate");
    }
  };

  return (
    <div>
      <h1>Login</h1>
      <form
        onSubmit={(e) => {
          e.preventDefault();
          handleSubmit();
        }}
      >
        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
        <button type="submit">Login</button>
      </form>

      <hr style={{ margin: "1.5rem 0" }} />

      <button type="button" onClick={startGoogleLogin}>
        Continua con Google
      </button>

      {error && <p>{error}</p>}
    </div>
  );
};

export default Auth;