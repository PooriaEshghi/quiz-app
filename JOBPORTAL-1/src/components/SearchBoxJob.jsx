import { useState } from "react";
import {
  Box,
  TextField,
  Button,
  ToggleButton,
  ToggleButtonGroup,
  Tooltip,
  Stack,
} from "@mui/material";

/**
 * Barra di ricerca job: keyword (LIKE) oppure semantica (embedding).
 * @param onSearch (term, mode) => void  mode: "keyword" | "semantic"
 * @param onReindex optional callback per reindicizzare embedding
 */
const SearchBoxJob = ({ onSearch, onReindex }) => {
  const [searchTerm, setSearchTerm] = useState("");
  const [mode, setMode] = useState("semantic");
  const [reindexing, setReindexing] = useState(false);

  const handleSubmit = (event) => {
    event.preventDefault();
    onSearch(searchTerm, mode);
  };

  const handleReindex = async () => {
    if (!onReindex) return;
    setReindexing(true);
    try {
      await onReindex();
    } finally {
      setReindexing(false);
    }
  };

  return (
    <Box sx={{ p: 2, maxWidth: 720 }}>
      <Stack spacing={1.5}>
        <ToggleButtonGroup
          exclusive
          size="small"
          value={mode}
          onChange={(_, value) => value && setMode(value)}
        >
          <ToggleButton value="semantic">Semantica (AI)</ToggleButton>
          <ToggleButton value="keyword">Keyword</ToggleButton>
        </ToggleButtonGroup>

        <Box
          component="form"
          onSubmit={handleSubmit}
          sx={{ display: "flex", gap: 1, flexWrap: "wrap" }}
        >
          <TextField
            fullWidth
            size="small"
            sx={{ flex: "1 1 240px" }}
            placeholder={
              mode === "semantic"
                ? 'Es. "remoto junior react" o "backend microservizi Java"'
                : "Cerca per parola esatta nel titolo/descrizione..."
            }
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
          <Button type="submit" variant="contained">
            Cerca
          </Button>
          {onReindex && (
            <Tooltip title="Rigenera embedding di tutti i job (Ollama nomic-embed-text)">
              <Button
                type="button"
                variant="outlined"
                color="secondary"
                disabled={reindexing}
                onClick={handleReindex}
              >
                {reindexing ? "Indicizzazione..." : "Reindex AI"}
              </Button>
            </Tooltip>
          )}
        </Box>
      </Stack>
    </Box>
  );
};

export default SearchBoxJob;
