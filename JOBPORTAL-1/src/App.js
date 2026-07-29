import { lazy, Suspense } from "react";
import "./App.css";
import Navbar from "./components/Navbar";
import { Routes, Route, Navigate } from "react-router-dom";
import RouteErrorBoundary from "./shared/components/RouteErrorBoundary";
import PageLoading from "./shared/components/PageLoading";

/**
 * Code-splitting per route: ogni page è un chunk separato.
 * <Suspense> mostra PageLoading finché il chunk non è scaricato.
 */
const Home = lazy(() => import("./pages/Home"));
const Jobs = lazy(() => import("./pages/Jobs"));
const Students = lazy(() => import("./pages/Students"));
const Auth = lazy(() => import("./components/Auth"));
const OAuthCallback = lazy(() => import("./pages/OAuthCallback"));
const QuizPage = lazy(() => import("./features/quiz/pages/QuizPage"));

function App() {
  return (
    <>
      <Navbar />
      {/*
        Ordine importante:
        ErrorBoundary (fuori) cattura errori di render / resource failed
        Suspense (dentro) cattura promise pending (lazy + data)
      */}
      <RouteErrorBoundary title="Errore nella pagina">
        <Suspense
          fallback={
            <PageLoading fullPage label="Caricamento pagina…" />
          }
        >
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/jobs" element={<Jobs />} />
            <Route path="/students" element={<Students />} />
            <Route path="/auth" element={<Auth />} />
            <Route path="/oauth/callback" element={<OAuthCallback />} />
            <Route path="/quiz" element={<QuizPage />} />
            <Route path="/allQuestions" element={<Navigate to="/quiz" replace />} />
          </Routes>
        </Suspense>
      </RouteErrorBoundary>
    </>
  );
}

export default App;
