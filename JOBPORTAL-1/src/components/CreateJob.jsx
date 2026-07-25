import { useState } from "react";
import {
  TextField,
  Button,
  Box,
  Typography,
  Stack,
  CircularProgress,
  Alert,
} from "@mui/material";
import AutoAwesomeIcon from "@mui/icons-material/AutoAwesome";
import { createJobPost } from "../api/posts-api";
import { generateJobDescription } from "../api/ai-api";

const emptyForm = {
  // postId NON serve: lo genera il DB (@GeneratedValue IDENTITY)
  postProfile: "",
  postDesc: "",
  reqExperience: "",
  postTechStack: "",
};

/** Backend JobPost.postDesc ha length=1000 */
const MAX_DESC = 1000;

function CreateJob({ onCreated }) {
  const [form, setForm] = useState(emptyForm);
  const [message, setMessage] = useState(null);
  const [saving, setSaving] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [aiError, setAiError] = useState(null);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prevForm) => ({
      ...prevForm,
      [name]: value,
    }));
  };

  const canGenerateAi =
    form.postProfile.trim() &&
    form.postTechStack.trim() &&
    form.reqExperience !== "" &&
    Number(form.reqExperience) >= 0 &&
    !generating &&
    !saving;

  const handleGenerateDescription = async () => {
    if (!canGenerateAi) return;

    setGenerating(true);
    setAiError(null);
    setMessage(null);

    try {
      const description = await generateJobDescription(
        form.postProfile.trim(),
        form.postTechStack.trim(),
        Number(form.reqExperience)
      );

      const text =
        typeof description === "string"
          ? description
          : String(description ?? "");

      setForm((prev) => ({
        ...prev,
        postDesc: text.slice(0, MAX_DESC),
      }));

      if (text.length > MAX_DESC) {
        setMessage(
          `Descrizione generata e troncata a ${MAX_DESC} caratteri (limite DB).`
        );
      }
    } catch (error) {
      console.error(error);
      const status = error?.response?.status;
      setAiError(
        status === 401 || status === 403
          ? "Non autorizzato a usare l'AI. Effettua il login."
          : "Errore nella generazione AI. Verifica che backend e Ollama siano attivi."
      );
    } finally {
      setGenerating(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage(null);
    setAiError(null);

    const payload = {
      postProfile: form.postProfile,
      postDesc: form.postDesc,
      reqExperience: Number(form.reqExperience),
      postTechStack: form.postTechStack
        .split(",")
        .map((s) => s.trim())
        .filter((s) => s),
    };

    try {
      const created = await createJobPost(payload);
      setMessage(`Job post creato con successo! ID: ${created.postId}`);
      setForm(emptyForm);
      onCreated();
    } catch (error) {
      console.error(error);
      setMessage("Errore nella creazione del job post");
    } finally {
      setSaving(false);
    }
  };

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      sx={{ maxWidth: 560, mx: "auto", p: 3 }}
    >
      <Typography variant="h5" gutterBottom>
        Nuovo Job Post
      </Typography>

      <Stack spacing={2}>
        <TextField
          label="Profilo"
          name="postProfile"
          value={form.postProfile}
          onChange={handleChange}
          required
          fullWidth
          helperText="Es. Junior Java Developer — usato anche dall'AI"
        />

        <TextField
          label="Anni di esperienza"
          name="reqExperience"
          type="number"
          value={form.reqExperience}
          onChange={handleChange}
          fullWidth
          inputProps={{ min: 0 }}
          required
        />

        <TextField
          label="Tech stack (separate da virgola)"
          name="postTechStack"
          value={form.postTechStack}
          onChange={handleChange}
          placeholder="Core Java, Spring Boot, Hibernate"
          fullWidth
          required
          helperText="L'AI usa profilo + esperienza + stack per generare la descrizione"
        />

        <Box>
          <Stack
            direction="row"
            alignItems="center"
            justifyContent="space-between"
            sx={{ mb: 1 }}
          >
            <Typography variant="subtitle2" color="text.secondary">
              Descrizione
            </Typography>
            <Button
              type="button"
              size="small"
              variant="outlined"
              color="secondary"
              startIcon={
                generating ? (
                  <CircularProgress size={16} color="inherit" />
                ) : (
                  <AutoAwesomeIcon fontSize="small" />
                )
              }
              onClick={handleGenerateDescription}
              disabled={!canGenerateAi}
            >
              {generating ? "Generazione..." : "Genera con AI"}
            </Button>
          </Stack>

          <TextField
            name="postDesc"
            value={form.postDesc}
            onChange={handleChange}
            multiline
            rows={5}
            fullWidth
            placeholder='Compila profilo, esperienza e stack, poi clicca "Genera con AI"'
            helperText={`${form.postDesc.length}/${MAX_DESC} caratteri`}
            inputProps={{ maxLength: MAX_DESC }}
          />
        </Box>

        {aiError && (
          <Alert severity="error" onClose={() => setAiError(null)}>
            {aiError}
          </Alert>
        )}

        <Button type="submit" variant="contained" disabled={saving || generating}>
          {saving ? "Salvataggio..." : "Crea Job"}
        </Button>

        {message && (
          <Alert
            severity={message.startsWith("Errore") ? "error" : "success"}
            onClose={() => setMessage(null)}
          >
            {message}
          </Alert>
        )}
      </Stack>
    </Box>
  );
}

export default CreateJob;
