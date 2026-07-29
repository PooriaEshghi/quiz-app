import { Suspense } from "react";
import PageLoading from "./PageLoading";

/**
 * Wrapper comodo su React.Suspense con fallback di default.
 *
 * Nota: gli errori della promise (reject) vanno all'Error Boundary genitore,
 * non a Suspense. Metti sempre ErrorBoundary FUORI da Suspense (o intorno).
 *
 * @param {{
 *   children: React.ReactNode,
 *   fallback?: React.ReactNode,
 *   label?: string,
 *   fullPage?: boolean,
 * }} props
 */
const SuspenseBoundary = ({
  children,
  fallback,
  label = "Caricamento…",
  fullPage = false,
}) => {
  return (
    <Suspense
      fallback={
        fallback ?? <PageLoading label={label} fullPage={fullPage} />
      }
    >
      {children}
    </Suspense>
  );
};

export default SuspenseBoundary;
