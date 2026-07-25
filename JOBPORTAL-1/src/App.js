import "./App.css";
import Navbar from "./components/Navbar";
import { Routes, Route } from "react-router-dom";
import Jobs from "./pages/Jobs";
import Students from "./pages/Students";
import Home from "./pages/Home";
import Auth from "./components/Auth";
import OAuthCallback from "./pages/OAuthCallback";
import QuizPage from "./pages/QuizPage"

function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/jobs" element={<Jobs />} />
        <Route path="/students" element={<Students />} />
        <Route path="/auth" element={<Auth />} />
        <Route path="/oauth/callback" element={<OAuthCallback />} />
        <Route path="/allQuestions" element={<QuizPage />} />
      </Routes>
    </>
  );
}

export default App;
