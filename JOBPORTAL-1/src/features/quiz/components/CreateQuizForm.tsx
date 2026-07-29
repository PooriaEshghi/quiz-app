import { useState, type ChangeEvent, type FormEvent } from "react";
import {
  Box,
  Button,
  MenuItem,
  TextField,
  Stack,
  Typography,
  Alert,
} from "@mui/material";
import { DEFAULT_CREATE_QUIZ, QUIZ_CATEGORIES } from "../constants";
import type { CreateQuizPayload, CreateQuizResult } from "../types";

export interface CreateQuizFormProps {
  onCreate?: (form: CreateQuizPayload) => Promise<CreateQuizResult | void>;
  loading?: boolean;
}

/** Form creazione quiz (category, numQ, title). */
const CreateQuizForm = ({ onCreate, loading = false }: CreateQuizFormProps) => {
  const [form, setForm] = useState<CreateQuizPayload>(DEFAULT_CREATE_QUIZ);
  const [localError, setLocalError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleChange =
    (field: keyof CreateQuizPayload) =>
    (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
      const raw = e.target.value;
      const value = field === "numQ" ? Number(raw) : raw;
      setForm((prev) => ({ ...prev, [field]: value }));
    };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLocalError(null);
    setSuccess(null);
    if (!form.title?.trim()) {
      setLocalError("Inserisci un titolo");
      return;
    }
    if (!form.numQ || form.numQ < 1) {
      setLocalError("Numero domande non valido");
      return;
    }
    try {
      const result = await onCreate?.(form);
      setSuccess(result?.message || "Quiz creato");
    } catch (err) {
      const message = err instanceof Error ? err.message : "Creazione fallita";
      setLocalError(message);
    }
  };

  return (
    <Box component="form" onSubmit={handleSubmit} noValidate>
      <Typography variant="h6" gutterBottom>
        Crea quiz
      </Typography>
      <Stack spacing={2} direction={{ xs: "column", sm: "row" }} flexWrap="wrap">
        <TextField
          select
          label="Categoria"
          value={form.category}
          onChange={handleChange("category")}
          size="small"
          sx={{ minWidth: 140 }}
        >
          {QUIZ_CATEGORIES.map((c) => (
            <MenuItem key={c} value={c}>
              {c}
            </MenuItem>
          ))}
        </TextField>
        <TextField
          label="N. domande"
          type="number"
          value={form.numQ}
          onChange={handleChange("numQ")}
          size="small"
          inputProps={{ min: 1, max: 20 }}
          sx={{ width: 120 }}
        />
        <TextField
          label="Titolo"
          value={form.title}
          onChange={handleChange("title")}
          size="small"
          sx={{ flex: 1, minWidth: 180 }}
        />
        <Button type="submit" variant="contained" disabled={loading}>
          {loading ? "Creazione…" : "Crea"}
        </Button>
      </Stack>
      {localError && (
        <Alert severity="error" sx={{ mt: 2 }}>
          {localError}
        </Alert>
      )}
      {success && (
        <Alert severity="success" sx={{ mt: 2 }}>
          {success}
        </Alert>
      )}
    </Box>
  );
};

export default CreateQuizForm;
