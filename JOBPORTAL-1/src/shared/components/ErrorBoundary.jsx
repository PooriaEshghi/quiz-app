import { Component } from "react";
import ErrorFallback from "./ErrorFallback";

/**
 * Error Boundary React (class component obbligatorio).
 *
 * Props rilevanti per la navigazione:
 * - onGoHome?: () => void  — callback "Vai alla home" (NON usare useNavigate qui:
 *                            le class non possono usare hooks; il navigate va passato
 *                            dal genitore function component, es. RouteErrorBoundary)
 * - onReset?: () => void
 * - resetKeys?: unknown[]
 * - title?: string
 * - fallback?: React.ComponentType
 * - onError?: (error, errorInfo) => void
 */
class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = {
      hasError: false,
      error: null,
      errorInfo: null,
    };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }

  componentDidCatch(error, errorInfo) {
    this.setState({ errorInfo });
    if (typeof this.props.onError === "function") {
      this.props.onError(error, errorInfo);
    }
    console.error("[ErrorBoundary]", error, errorInfo);
  }

  componentDidUpdate(prevProps) {
    const { resetKeys } = this.props;
    const { hasError } = this.state;
    if (!hasError || !resetKeys) return;

    const prev = prevProps.resetKeys || [];
    const next = resetKeys || [];
    const changed =
      prev.length !== next.length ||
      prev.some((key, i) => !Object.is(key, next[i]));

    if (changed) {
      this.reset();
    }
  }

  reset = () => {
    this.setState({ hasError: false, error: null, errorInfo: null });
    if (typeof this.props.onReset === "function") {
      this.props.onReset();
    }
  };

  /**
   * "Vai alla home": resetta lo stato errore + chiama la callback di navigazione.
   * Così, se resti sulla stessa URL, il boundary non resta bloccato in hasError.
   */
  goHome = () => {
    this.reset();
    if (typeof this.props.onGoHome === "function") {
      this.props.onGoHome();
    }
  };

  render() {
    const { hasError, error, errorInfo } = this.state;
    const { children, fallback: Fallback, title, onGoHome } = this.props;

    if (!hasError) {
      return children;
    }

    const fallbackProps = {
      error,
      errorInfo,
      onReset: this.reset,
      // passa goHome solo se il genitore ha fornito onGoHome
      onGoHome: typeof onGoHome === "function" ? this.goHome : undefined,
      title,
    };

    if (Fallback) {
      return <Fallback {...fallbackProps} />;
    }

    return <ErrorFallback {...fallbackProps} />;
  }
}

export default ErrorBoundary;
