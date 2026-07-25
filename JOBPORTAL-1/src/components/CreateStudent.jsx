import { useRef, useState } from "react";
import {
  TextField,
  Button,
  Box,
  Typography,
  Stack,
  Alert,
  Divider,
  CircularProgress,
} from "@mui/material";
import { createStudent } from "../api/students-api";
import { studentDraftFromAudio, parseStudentFromText } from "../api/speech-api";

const emptyForm = {
  name: "",
  marks: "",
  bio: "",
};

function getSpeechRecognition() {
  const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
  return SR ? new SR() : null;
}

function CreateStudent({ onCreated }) {
  const [form, setForm] = useState(emptyForm);
  const [message, setMessage] = useState(null);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  const [recording, setRecording] = useState(false);
  const [dictating, setDictating] = useState(false);
  const [audioBlob, setAudioBlob] = useState(null);
  const [audioUrl, setAudioUrl] = useState(null);
  const [transcript, setTranscript] = useState("");
  const [speechLoading, setSpeechLoading] = useState(false);

  const mediaRecorderRef = useRef(null);
  const chunksRef = useRef([]);
  const fileInputRef = useRef(null);
  const recognitionRef = useRef(null);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prevForm) => ({
      ...prevForm,
      [name]: value,
    }));
  };

  const applyDraft = (draft, successMsg) => {
    setTranscript(draft.transcript || draft.text || "");
    setForm({
      name: draft.name || "",
      marks: draft.marks != null ? String(draft.marks) : "",
      bio: draft.bio || draft.transcript || "",
    });
    setMessage(successMsg);
  };

  const clearAudio = () => {
    if (audioUrl) {
      URL.revokeObjectURL(audioUrl);
    }
    setAudioBlob(null);
    setAudioUrl(null);
    setTranscript("");
    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const startRecording = async () => {
    setError(null);
    setMessage(null);
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const mime = MediaRecorder.isTypeSupported("audio/webm;codecs=opus")
        ? "audio/webm;codecs=opus"
        : "audio/webm";
      const recorder = new MediaRecorder(stream, { mimeType: mime });
      chunksRef.current = [];
      recorder.ondataavailable = (ev) => {
        if (ev.data && ev.data.size > 0) {
          chunksRef.current.push(ev.data);
        }
      };
      recorder.onstop = () => {
        stream.getTracks().forEach((t) => t.stop());
        const blob = new Blob(chunksRef.current, { type: mime.split(";")[0] });
        if (audioUrl) {
          URL.revokeObjectURL(audioUrl);
        }
        setAudioBlob(blob);
        setAudioUrl(URL.createObjectURL(blob));
      };
      mediaRecorderRef.current = recorder;
      recorder.start();
      setRecording(true);
    } catch (err) {
      console.error(err);
      setError(
        "Microfono non disponibile. Usa «Dettatura browser» o carica un file."
      );
    }
  };

  const stopRecording = () => {
    const rec = mediaRecorderRef.current;
    if (rec && rec.state !== "inactive") {
      rec.stop();
    }
    setRecording(false);
  };

  const onFileSelected = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (audioUrl) {
      URL.revokeObjectURL(audioUrl);
    }
    setAudioBlob(file);
    setAudioUrl(URL.createObjectURL(file));
    setError(null);
    setMessage(null);
  };

  /** Whisper Docker → Ollama parse (richiede docker compose up -d whisper). */
  const handleWhisperFill = async () => {
    if (!audioBlob) {
      setError("Registra o carica un audio prima (oppure usa Dettatura browser).");
      return;
    }
    setSpeechLoading(true);
    setError(null);
    setMessage(null);
    try {
      const draft = await studentDraftFromAudio(audioBlob, "it");
      applyDraft(
        draft,
        "Campi compilati con Whisper+Ollama. Controlla e premi «Crea Studente»."
      );
    } catch (err) {
      console.error(err);
      const detail =
        err?.response?.data?.error ||
        err?.message ||
        "Whisper non raggiungibile";
      setError(
        `${detail}\n\n` +
          "Whisper non è in esecuzione su :9000. Opzioni:\n" +
          "1) Avvia Docker Desktop, poi: docker compose up -d whisper\n" +
          "2) Oppure usa «Dettatura browser» (senza Docker)."
      );
    } finally {
      setSpeechLoading(false);
    }
  };

  /**
   * Fallback SENZA Docker: Web Speech API (Chrome/Edge) → testo → parse Ollama.
   */
  const handleBrowserDictate = () => {
    const recognition = getSpeechRecognition();
    if (!recognition) {
      setError(
        "Dettatura browser non supportata. Usa Chrome/Edge, oppure avvia Whisper con Docker."
      );
      return;
    }
    setError(null);
    setMessage(null);
    recognition.lang = "it-IT";
    recognition.interimResults = false;
    recognition.continuous = false;

    recognition.onstart = () => setDictating(true);
    recognition.onerror = (ev) => {
      setDictating(false);
      setError(`Dettatura fallita: ${ev.error || "errore microfono"}`);
    };
    recognition.onend = () => setDictating(false);
    recognition.onresult = async (ev) => {
      const text = Array.from(ev.results)
        .map((r) => r[0].transcript)
        .join(" ")
        .trim();
      if (!text) {
        setError("Nessun testo riconosciuto. Riprova.");
        return;
      }
      setTranscript(text);
      setSpeechLoading(true);
      try {
        const draft = await parseStudentFromText(text);
        applyDraft(
          { ...draft, transcript: draft.transcript || text },
          "Campi compilati con dettatura browser + Ollama (senza Whisper)."
        );
      } catch (err) {
        console.error(err);
        // Se Ollama/parse fallisce, almeno metti il testo in bio
        setForm((prev) => ({
          ...prev,
          bio: text,
        }));
        setMessage(
          "Trascrizione browser ok; parse Ollama fallito. Compila a mano nome/voto."
        );
        setError(err?.response?.data?.error || err?.message || "Parse fallito");
      } finally {
        setSpeechLoading(false);
      }
    };

    recognitionRef.current = recognition;
    recognition.start();
  };

  const stopDictation = () => {
    try {
      recognitionRef.current?.stop();
    } catch {
      /* ignore */
    }
    setDictating(false);
  };

  /** Se hai già la trascrizione, riparse con Ollama. */
  const handleParseTranscript = async () => {
    if (!transcript.trim()) {
      setError("Inserisci o genera prima una trascrizione.");
      return;
    }
    setSpeechLoading(true);
    setError(null);
    try {
      const draft = await parseStudentFromText(transcript.trim());
      applyDraft(
        { ...draft, transcript: draft.transcript || transcript },
        "Campi aggiornati da trascrizione + Ollama."
      );
    } catch (err) {
      setError(err?.response?.data?.error || err?.message || "Parse fallito");
    } finally {
      setSpeechLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage(null);
    setError(null);

    const payload = {
      name: form.name,
      marks: Number(form.marks),
      bio: form.bio,
    };

    try {
      const created = await createStudent(payload);
      setMessage(`Studente creato con successo! ID: ${created.rollNo}`);
      setForm(emptyForm);
      clearAudio();
      onCreated();
    } catch (err) {
      console.error(err);
      setError(
        "Errore nella creazione del studente (serve login JWT se POST protetto)."
      );
    } finally {
      setSaving(false);
    }
  };

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      sx={{ maxWidth: 520, mx: "auto", p: 3 }}
    >
      <Typography variant="h5" gutterBottom>
        Nuovo Studente
      </Typography>

      <Box
        sx={{
          mb: 2,
          p: 2,
          border: "1px dashed",
          borderColor: "divider",
          borderRadius: 1,
          bgcolor: "action.hover",
        }}
      >
        <Typography variant="subtitle1" gutterBottom>
          Crea da voce / audio (locale, no OpenAI)
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
          Preferito: Whisper Docker. Se Docker non parte, usa{" "}
          <strong>Dettatura browser</strong> (Chrome/Edge) + Ollama.
          <br />
          Esempio: «Mi chiamo Mario Rossi con voto 85. Bio: appassionato di ML.»
        </Typography>

        <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap sx={{ mb: 1 }}>
          {!dictating ? (
            <Button
              variant="contained"
              color="primary"
              onClick={handleBrowserDictate}
              disabled={speechLoading || recording}
            >
              Dettatura browser
            </Button>
          ) : (
            <Button variant="contained" color="error" onClick={stopDictation}>
              Stop dettatura
            </Button>
          )}

          {!recording ? (
            <Button
              variant="outlined"
              onClick={startRecording}
              disabled={speechLoading || dictating}
            >
              Registra file
            </Button>
          ) : (
            <Button variant="contained" color="error" onClick={stopRecording}>
              Stop registrazione
            </Button>
          )}

          <Button
            variant="outlined"
            component="label"
            disabled={recording || speechLoading || dictating}
          >
            Carica file
            <input
              ref={fileInputRef}
              type="file"
              hidden
              accept="audio/*,.webm,.wav,.mp3,.m4a,.ogg"
              onChange={onFileSelected}
            />
          </Button>

          <Button
            variant="contained"
            color="secondary"
            onClick={handleWhisperFill}
            disabled={!audioBlob || speechLoading || recording || dictating}
          >
            {speechLoading ? (
              <>
                <CircularProgress size={18} sx={{ mr: 1 }} color="inherit" />
                Elaborazione…
              </>
            ) : (
              "Whisper + compila"
            )}
          </Button>

          <Button
            variant="outlined"
            onClick={handleParseTranscript}
            disabled={!transcript.trim() || speechLoading}
          >
            Parse testo → form
          </Button>

          {(audioBlob || transcript) && (
            <Button variant="text" onClick={clearAudio} disabled={speechLoading}>
              Pulisci
            </Button>
          )}
        </Stack>

        {dictating && (
          <Alert severity="info" sx={{ mb: 1 }}>
            Ascolto… parla ora (italiano).
          </Alert>
        )}

        {audioUrl && (
          <Box sx={{ mt: 1 }}>
            <audio controls src={audioUrl} style={{ width: "100%" }} />
          </Box>
        )}

        <TextField
          label="Trascrizione (modificabile)"
          value={transcript}
          onChange={(e) => setTranscript(e.target.value)}
          multiline
          minRows={2}
          fullWidth
          sx={{ mt: 1.5 }}
          size="small"
          placeholder="Qui appare il testo da voce, oppure scrivilo a mano e premi Parse testo → form"
        />
      </Box>

      <Divider sx={{ mb: 2 }} />

      <Stack spacing={2}>
        <TextField
          label="Nome"
          name="name"
          value={form.name}
          onChange={handleChange}
          required
        />
        <TextField
          label="Punteggio"
          name="marks"
          type="number"
          value={form.marks}
          onChange={handleChange}
          required
          inputProps={{ min: 0, max: 100 }}
        />
        <TextField
          label="Bio / testo (diventa embedding)"
          name="bio"
          value={form.bio}
          onChange={handleChange}
          multiline
          minRows={3}
          placeholder="Es. Appassionato di matematica e machine learning..."
        />

        <Button type="submit" variant="contained" disabled={saving || speechLoading}>
          {saving ? "Salvataggio..." : "Crea Studente"}
        </Button>

        {message && (
          <Alert severity="success" sx={{ whiteSpace: "pre-wrap" }}>
            {message}
          </Alert>
        )}
        {error && (
          <Alert severity="error" sx={{ whiteSpace: "pre-wrap" }}>
            {error}
          </Alert>
        )}
      </Stack>
    </Box>
  );
}

export default CreateStudent;
