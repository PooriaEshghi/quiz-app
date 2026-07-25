# Roadmap — Crea Studente da audio (Speech-to-Text)

Obiettivo: permettere di **creare uno studente parlando** (microfono o file audio).
Il backend fa **trascrizione (STT)** e, se serve, **estrazione strutturata**
`name / marks / bio` dal testo, poi riusa il flusso create + embedding già esistente.

- **Progetto:** `spring-boot-rest` + frontend `JOBPORTAL-1`
- **Stack attuale:** Spring Boot 4.1, Java 21, Spring AI 2.0, Ollama (chat + embed),
  PostgreSQL/pgvector, Redis Vector (opzionale), React (MUI)
- **Data roadmap:** 2026-07-23
- **Vincolo:** **niente OpenAI API key** → STT = Whisper locale (Docker), parse = Ollama
- **STATO implementazione (2026-07-23):** MVP path locale implementato
  - Backend: `SpeechController`, `LocalWhisperTranscriptionService`, `StudentSpeechParseService`
  - Frontend: `CreateStudent` con registra/carica + «Trascrivi e compila»
  - Compose: service `whisper` (porta 9000)

---

## Concetto (user journey)

```
[UI Students]
  Microfono / upload audio (webm, wav, mp3)
        │
        ▼
POST /students/from-audio   (multipart: file)
        │
        ▼
┌───────────────────────────┐
│ 1) Speech-to-Text (STT)   │  → testo grezzo
│ 2) Parse / LLM extract    │  → { name, marks, bio }
│ 3) StudentService.create  │  → DB + embedding (pgvector/Redis)
└───────────────────────────┘
        │
        ▼
Studente creato + reindex automatico (come create classica)
```

Esempio parlato (IT):

> «Crea lo studente *Mario Rossi* con voto *85*.  
> Bio: appassionato di matematica e machine learning.»

Risultato atteso:

```json
{
  "name": "Mario Rossi",
  "marks": 85,
  "bio": "appassionato di matematica e machine learning"
}
```

---

## Scelta modello STT (decisione architetturale)

| Opzione | Come | Pro | Contro | Consigliata per |
|--------|------|-----|--------|-----------------|
| **A. OpenAI Whisper via Spring AI** | `spring-ai-starter-model-openai` + `AudioTranscriptionModel` (`whisper-1` / `gpt-4o-transcribe`) | Integrazione ufficiale Spring AI, qualità alta, italiano OK | API key + costo + dati in cloud | MVP veloce se hai già OpenAI |
| **B. Whisper locale (faster-whisper / whisper.cpp)** | Microservizio HTTP Python o processo locale; Spring chiama `POST /transcribe` | 100% on-prem, gratis a volume, privacy | Extra container / GPU utile | Allineato a Ollama “tutto locale” |
| **C. Browser Web Speech API** | `SpeechRecognition` in React, invii solo testo al backend | Zero STT server-side | Chrome-centric, qualità variabile offline, privacy browser | Prototipo UI in 1 ora |
| **D. Ollama “audio nativo”** | — | — | **Ollama non è lo standard STT** (chat/embed, non Whisper di serie) | Non usarla come path primario |

**Raccomandazione roadmap (pratica):**

1. **Fase 0 UI:** opzione **C** (Web Speech) per demo immediata “parla → form”.  
2. **Fase core backend:** opzione **B** (Whisper locale in Docker) *oppure* **A** se preferisci zero ops e accetti cloud.  
3. Tenere l’interfaccia `TranscriptionService` astratta → si può switchare A/B con config.

```yaml
# bozza config futura
app:
  speech:
    provider: local-whisper   # local-whisper | openai | browser-only
```

---

## Architettura target

```
React CreateStudent
  ├─ [opz.] Web Speech API → testo live nel form
  └─ Upload / record audio ──multipart──► StudentAudioController
                                              │
                    SpeechTranscriptionService │  (provider plug-in)
                                              ▼
                                         testo grezzo
                                              │
                    StudentSpeechParseService  │  (regex leggero + ChatClient Ollama)
                                              ▼
                                    Student {name, marks, bio}
                                              │
                                      StudentService.create
                                              ▼
                              index embedding (pgvector / Redis)
```

---

## Fasi di implementazione

### Fase 0 — Design contratto API e UX  (0.5 giorno)

**Obiettivo:** fissare contratti prima di scrivere codice.

| Endpoint | Metodo | Input | Output |
|----------|--------|-------|--------|
| `/students/from-audio` | `POST` multipart | `file` (audio), opz. `language=it` | `Student` creato **oppure** draft |
| `/ai/speech/transcribe` | `POST` multipart | `file` | `{ "text": "..." }` |
| `/ai/speech/parse-student` | `POST` JSON | `{ "text": "..." }` | `{ name, marks, bio, confidence }` |

Modalità UX (scegliere una o entrambe):

1. **One-shot:** audio → studente creato subito.  
2. **Review:** audio → form precompilato → utente conferma “Crea”.

**Raccomandato:** modalità **Review** (meno errori su marks/name).

**Criteri done:** OpenAPI sketch + mock UI wireframe (microfono, preview testo, conferma).

---

### Fase 1 — UI: registrazione / upload audio  (0.5–1 giorno)

**Frontend (`JOBPORTAL-1`)**

- Nuovo pezzo in `CreateStudent.jsx` o componente `StudentAudioCapture.jsx`:
  - Bottone **Registra** (`MediaRecorder` → `audio/webm`)
  - Bottone **Carica file** (`.webm`, `.wav`, `.mp3`, `.m4a`)
  - Preview durata + player
  - Area **testo trascritto** (editabile)
  - Campi form `name` / `marks` / `bio` precompilati
  - CTA **Crea studente** (flusso esistente `createStudent`)

**Vincoli browser**

- HTTPS o `localhost` per microfono
- Preferire `audio/webm;codecs=opus` (Chrome/Edge)

**Criteri done:** si registra e si ottiene un `Blob` inviabile con `FormData`.

---

### Fase 2 — Backend: upload + validazione  (0.5 giorno)

**Spring**

- `POST /ai/speech/transcribe` e/o `POST /students/from-audio`
- `multipart/form-data`, max size in `application.yaml`:

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 15MB
      max-request-size: 15MB
```

- Validazioni: content-type audio, durata max (~2 min MVP), reject file vuoti
- Security: stesso livello di `POST /students/create` (JWT/authenticated)

**Criteri done:** endpoint accetta file e restituisce errore chiaro se non audio.

---

### Fase 3 — Provider STT  (1–2 giorni)  ★ core

#### 3a — Interfaccia comune

```java
public interface SpeechTranscriptionService {
    /** @param language BCP-47 es. "it", "en" (opzionale) */
    String transcribe(byte[] audioBytes, String contentType, String language);
}
```

#### 3b — Provider Local Whisper (consigliato on-prem)

- Container es. `onerahmet/openai-whisper-asr-webservice` **oppure**
  piccolo FastAPI + `faster-whisper` (modello `base` o `small` per IT).
- Spring: `RestClient` / `WebClient` → `POST` audio → testo.
- docker-compose service `whisper` su porta dedicata (es. `9000`).

#### 3c — Provider OpenAI (alternativa MVP cloud)

- Dipendenza Spring AI audio transcription OpenAI
- Config:

```yaml
spring:
  ai:
    model:
      audio:
        transcription: openai
    openai:
      api-key: ${OPENAI_API_KEY}
      audio:
        transcription:
          options:
            model: whisper-1
            language: it
            response-format: text
```

- Bean: `AudioTranscriptionModel` → implementazione `SpeechTranscriptionService`

**Criteri done:** dato un file “Ciao, mi chiamo Mario…” → testo italiano utilizzabile.

---

### Fase 4 — Da testo a Student (parsing)  (0.5–1 giorno)

Due step (meglio entrambi, cascata):

1. **Regex / euristica leggera** (veloce, zero LLM):
   - pattern “mi chiamo X”, “voto N”, “bio: …”
2. **LLM Ollama** (già in stack, `ChatClient`) se regex incompleta:

```
System: Estrai JSON stretto { "name", "marks", "bio" } dal testo italiano.
        marks intero 0-100. Se manca un campo usa null.
User: <testo trascritto>
```

Service: `StudentSpeechParseService.parse(String transcript) → StudentDraft`

**Criteri done:** testo di esempio → JSON valido; form UI precompilato.

---

### Fase 5 — Orchestrazione create  (0.5 giorno)

```
transcribe → parse → (review UI) → StudentService.createStudentRepo
```

- Riuso **integrale** di create esistente (embedding pgvector/Redis automatici)
- Endpoint one-shot opzionale `POST /students/from-audio?autoCreate=true`
- Logging/audit (già avete AOP) su create da audio

**Criteri done:** uno studente creato da audio compare in tabella + chart + search semantica.

---

### Fase 6 — UX polish + errori  (0.5 giorno)

- Loading “Trascrizione in corso…”
- Mostra transcript grezzo + bozza campi
- Messaggi: microfono negato, file troppo grande, STT down, parse fallito
- Bottone “Ritrascrivi” / “Solo riempi form senza creare”
- (Opz.) Web Speech API come fallback se Whisper offline

**Criteri done:** happy path + 3 error path gestiti in UI.

---

### Fase 7 — Test e hardening  (0.5–1 giorno)

| Test | Cosa |
|------|------|
| Unit | parse testo → StudentDraft |
| Integration | mock STT → create student |
| Manuale | microfono reale IT, rumore leggero |
| Security | solo autenticati; size limit; no path traversal temp files |
| Cleanup | file temp cancellati dopo transcribe |

Metriche utili (log): durata audio, latenza STT, confidence parse (se disponibile).

---

## Ordine di lavoro consigliato (sprint ~3–5 giorni)

| Giorno | Focus |
|--------|--------|
| 1 | Fase 0 + Fase 1 (UI record/upload) + Web Speech opzionale per demo |
| 2 | Fase 2 + Fase 3 (STT provider: Whisper locale **o** OpenAI) |
| 3 | Fase 4 + Fase 5 (parse + create + embedding) |
| 4 | Fase 6 + Fase 7 (polish, test, docker-compose whisper) |

---

## Dipendenze / prerequisiti

- [ ] Microfono funzionante + browser su `localhost`
- [ ] Ollama già ok (`llama3.2:3b`) per parse strutturato
- [ ] (Path B) Docker per Whisper **oppure** (Path A) `OPENAI_API_KEY`
- [ ] Limiti multipart configurati
- [ ] Security: `POST` audio non `permitAll` in produzione

---

## Fuori scope (v1)

- Streaming real-time STT WebSocket (solo batch file/blob)
- Diarizzazione multi-speaker
- TTS (text-to-speech) risposta vocale
- Mobile nativo (solo web)
- Training custom ASR

Possibile **v2:** streaming + conferma vocale + multi-lingua automatica.

---

## Rischi e mitigazioni

| Rischio | Mitigazione |
|---------|-------------|
| Whisper locale lento su CPU | modello `base`/`small`; timeout generosi; progress UI |
| marks riconosciuto male (“ottantacinque”) | LLM parse + review UI obbligatoria |
| Formato audio browser non supportato | accettare webm/opus; documentare; convertire con ffmpeg se serve |
| Costi OpenAI | path locale B; cache non necessaria per create one-off |
| Privacy audio | preferire on-prem; non loggare audio grezzo |

---

## Definition of Done (feature completa)

- [ ] Da pagina Students posso registrare o caricare audio
- [ ] Vedo la trascrizione e posso correggerla
- [ ] I campi name/marks/bio si riempiono automaticamente
- [ ] Alla conferma lo studente è in DB con embedding
- [ ] Funziona in italiano
- [ ] Errori STT/parse gestiti senza crash
- [ ] Documentato in changelog + proprietà `app.speech.*`

---

## Prossimo passo operativo

Quando vuoi implementare, ordine minimo di PR:

1. **PR1** — UI capture + endpoint stub `transcribe` (echo mock)  
2. **PR2** — Provider STT reale (Whisper locale **o** OpenAI)  
3. **PR3** — Parse LLM + create student + wiring CreateStudent  

Dimmi path **A (OpenAI)** o **B (Whisper locale)** e partiamo dalla PR1.
