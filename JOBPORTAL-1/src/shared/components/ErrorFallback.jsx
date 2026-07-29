import {
  Box,
  Button,
  Container,
  Paper,
  Stack,
  Typography,
  Alert,
} from "@mui/material";

/**
 * UI di fallback mostrata dall'Error Boundary.
 */
const ErrorFallback = ({
  error,
  errorInfo,
  onReset,
  onGoHome,
  title = "Qualcosa è andato storto",
  showDetails = process.env.NODE_ENV === "development",
}) => {
  const message =
    error?.message ||
    (typeof error === "string" ? error : "Errore imprevisto nell'interfaccia");

  return (
    <Container maxWidth="sm" sx={{ py: 6 }}>
      <Paper variant="outlined" sx={{ p: 4 }}>
        <Stack spacing={2} alignItems="stretch">
          <Typography variant="h5" fontWeight={700} component="h1">
            {title}
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Si è verificato un errore durante il rendering. Puoi riprovare o
            tornare alla home.
          </Typography>

          <Alert severity="error" sx={{ wordBreak: "break-word" }}>
            {message}
          </Alert>

          {showDetails && errorInfo?.componentStack && (
            <Box
              component="pre"
              sx={{
                m: 0,
                p: 2,
                maxHeight: 220,
                overflow: "auto",
                fontSize: 12,
                bgcolor: "action.hover",
                borderRadius: 1,
                whiteSpace: "pre-wrap",
              }}
            >
              {errorInfo.componentStack}
            </Box>
          )}

          <Stack direction={{ xs: "column", sm: "row" }} spacing={1.5}>
            {onReset && (
              <Button variant="contained" onClick={onReset} fullWidth>
                Riprova
              </Button>
            )}
            {onGoHome && (
              <Button variant="outlined" onClick={onGoHome} fullWidth>
                Vai alla home
              </Button>
            )}
          </Stack>
        </Stack>
      </Paper>
    </Container>
  );
};

export default ErrorFallback;
