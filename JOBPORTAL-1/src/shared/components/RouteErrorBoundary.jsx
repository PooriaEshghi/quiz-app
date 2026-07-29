import { useCallback } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import ErrorBoundary from "./ErrorBoundary";

/**
 * Error Boundary legato alla route corrente.
 *
 * Qui (function component) possiamo usare useNavigate e passare onGoHome
 * alla class ErrorBoundary come semplice callback.
 */
const RouteErrorBoundary = ({ children, title, homePath = "/" }) => {
  const location = useLocation();
  const navigate = useNavigate();

  const handleGoHome = useCallback(() => {
    navigate(homePath);
  }, [navigate, homePath]);

  return (
    <ErrorBoundary
      resetKeys={[location.pathname, location.search]}
      title={title}
      onGoHome={handleGoHome}
      onError={(error) => {
        console.error("[RouteErrorBoundary]", location.pathname, error);
      }}
    >
      {children}
    </ErrorBoundary>
  );
};

export default RouteErrorBoundary;
