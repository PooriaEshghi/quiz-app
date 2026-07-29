import { useState } from "react";
import { Button, Stack, Typography, Paper } from "@mui/material";

/**
 * Solo development: forza un throw in RENDER per testare l'Error Boundary.
 *
 * Importante: l'Error Boundary NON cattura errori in onClick/async.
 * Per questo usiamo uno state: al click settiamo "boom", al re-render facciamo throw.
 */
const ErrorBoundaryTester = () => {
  const [boom, setBoom] = useState(false);

  if (process.env.NODE_ENV !== "development") {
    return null;
  }

  if (boom) {
    // throw in render → RouteErrorBoundary lo cattura
    throw new Error("Test Error Boundary: crash simulato dal pulsante di prova");
  }

  return (
    <Paper
      variant="outlined"
      sx={{
        mt: 3,
        p: 2,
        borderStyle: "dashed",
        borderColor: "warning.main",
        bgcolor: "warning.50",
      }}
    >
      <Stack spacing={1}>
        <Typography variant="subtitle2" fontWeight={700}>
          Dev only — Test Error Boundary
        </Typography>
        <Typography variant="caption" color="text.secondary" component="div">
          Clicca per far crashare il <strong>render</strong> (non un errore Axios).
          Dovresti vedere il fallback app (“Riprova” / “Vai alla home”) e la Navbar
          ancora usabile. L’overlay rosso CRA è disattivato via{" "}
          <code>craco.config.js</code> (runtimeErrors: false).
        </Typography>
        <Button
          size="small"
          color="warning"
          variant="contained"
          onClick={() => setBoom(true)}
          sx={{ alignSelf: "flex-start" }}
        >
          Simula crash UI
        </Button>
      </Stack>
    </Paper>
  );
};

export default ErrorBoundaryTester;
