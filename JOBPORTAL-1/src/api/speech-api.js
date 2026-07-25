import axios from "axios";

const API_BASE = "http://localhost:8080/ai/speech";

/**
 * Solo trascrizione: audio → testo.
 * @param {Blob|File} file
 * @param {string} [language='it']
 */
export async function transcribeAudio(file, language = "it") {
  const form = new FormData();
  form.append("file", file, file.name || "recording.webm");
  if (language) {
    form.append("language", language);
  }
  const { data } = await axios.post(`${API_BASE}/transcribe`, form, {
    headers: { "Content-Type": "multipart/form-data" },
    timeout: 180000,
  });
  return data; // { text }
}

/**
 * Pipeline: audio → Whisper STT → Ollama parse → draft studente.
 * Non crea lo studente: solo bozza per il form.
 * @returns {{ name, marks, bio, transcript }}
 */
export async function studentDraftFromAudio(file, language = "it") {
  const form = new FormData();
  form.append("file", file, file.name || "recording.webm");
  if (language) {
    form.append("language", language);
  }
  const { data } = await axios.post(`${API_BASE}/from-audio`, form, {
    headers: { "Content-Type": "multipart/form-data" },
    timeout: 180000,
  });
  return data;
}

/**
 * Solo parse testo → { name, marks, bio, transcript }.
 */
export async function parseStudentFromText(text) {
  const { data } = await axios.post(`${API_BASE}/parse-student`, { text });
  return data;
}
