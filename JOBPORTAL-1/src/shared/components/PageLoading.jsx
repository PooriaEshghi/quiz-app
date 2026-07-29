import { Box, CircularProgress, Typography, Stack } from "@mui/material";

/**
 * Fallback UI per <Suspense> (code-split o data loading).
 *
 * @param {{ label?: string, fullPage?: boolean, minHeight?: number | string }} props
 */
const PageLoading = ({
  label = "Caricamento…",
  fullPage = false,
  minHeight = 200,
}) => {
  return (
    <Box
      display="flex"
      alignItems="center"
      justifyContent="center"
      minHeight={fullPage ? "50vh" : minHeight}
      width="100%"
      py={3}
      role="status"
      aria-live="polite"
      aria-busy="true"
    >
      <Stack spacing={2} alignItems="center">
        <CircularProgress size={fullPage ? 40 : 32} />
        <Typography variant="body2" color="text.secondary">
          {label}
        </Typography>
      </Stack>
    </Box>
  );
};

export default PageLoading;
