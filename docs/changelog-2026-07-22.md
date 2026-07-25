# Changelog — 2026-07-22

Riepilogo della sessione. Progetto: **job portal** (`spring-boot-rest` + `JOBPORTAL-1`).  
Temi: **Spring AI + Ollama**, generazione/riassunto job, **embedding e ricerca semantica**, fix UI, docs.

> **Vincolo di progetto:** solo open-source / Maven Central; LLM locale via Ollama (gratis).  
> Roadmap dedicata: **`roadmap-spring-ai.md`**.

---

## 1. Spring AI + Ollama (backend) ✅

- **`pom.xml`**: BOM Spring AI `2.0.0` + `spring-ai-starter-model-ollama`.
- **`application.yaml`**:
  - chat: `llama3.2:3b`
  - embedding: `nomic-embed-text`
  - `spring.ai.model.chat` / `embedding` = `ollama`
- **`AiService`**: `generateJobDescription`, `summarizeJob` via `ChatClient`.
- **`AiController`**:
  - `POST /ai/jobs/describe`
  - `GET /ai/jobs/{id}/summary`
- **Security**: `GET/POST /ai/**` aperti in dev (demo).

---

## 2. Frontend — Genera con AI + Riassunto ✅

- **`ai-api.js`**: client verso `/ai/*` (path allineati al backend; base `localhost:8080`).
- **`CreateJob.jsx`**: bottone **Genera con AI** (profilo + stack + anni → `postDesc`, max 1000 char).
- **`JobCard.jsx` / `Search.jsx`**: **Riassunto AI** per card; summary mappato per `postId`; loading state.
- Fix ESLint / wiring props (handler e summary non erano passati alle card).

---

## 3. Embedding + ricerca semantica ✅

Scelta: vettori in tabella **`job_embedding`** (JSON TEXT) + **cosine similarity** in Java  
(niente estensione pgvector — più semplice sul Postgres locale Windows).

| Componente | Ruolo |
|---|---|
| `JobEmbedding` + repo | Persistenza vettori 1:1 col job |
| `JobSemanticService` | index / remove / search / reindexAll |
| `JobService` | index su create/update; remove su delete |
| `GET /jobs/semantic?q=&topK=` | Search in linguaggio naturale |
| `POST /jobs/semantic/reindex` | Reindicizza tutti i job |

Frontend:

- Toggle **Semantica (AI)** / **Keyword** in `SearchBoxJob.jsx`
- Bottone **Reindex AI**
- `fetchPostsBySemantic` / `reindexJobEmbeddings` in `posts-api.js`

### Fix runtime odierno

- **Startup failure** `ObjectMapper` bean mancante → `ObjectMapper` istanziato **dentro**
  `JobSemanticService` (non più constructor-injection). Compile OK.

### Nota `@Transactional`

Usata su index/remove/reindex/search del semantic service per confini JPA chiari
(write coerenti; `readOnly` sulla search). Dettaglio discusso in sessione.

---

## 4. Documentazione ✅

| File | Contenuto |
|---|---|
| **`roadmap-spring-ai.md`** (nuovo) | Fasi 1–6 fatte, fase 7 next, checklist avvio |
| **`changelog-2026-07-22.md`** (questo) | Riepilogo giornata |

---

## Stato a fine giornata (chiusura)

| Area | Stato |
|---|---|
| Codice AI + embedding | Implementato, **compile OK** |
| UI Genera AI / Search semantica | Implementata |
| Roadmap AI | Scritta e allineata |
| Smoke test completo Ollama end-to-end | **Da rifare** a prossima sessione (reindex + query + describe) |
| Fine-tuning / pgvector / match student–job | **Non in scope** oggi (roadmap §Fase 7) |

---

## Prossima sessione — da dove ripartire

1. Avviare Postgres `:5433` + Ollama (`llama3.2:3b`, `nomic-embed-text`).
2. `mvn spring-boot:run` in `spring-boot-rest`.
3. `POST /jobs/semantic/reindex` (o bottone UI).
4. Provare search semantica e **Genera con AI**.
5. Opzionale hardening: JWT obbligatorio su `/ai/**` e reindex; secret fuori dal git.

Checklist comandi: vedi **`roadmap-spring-ai.md`** §Checklist avvio rapido.

```powershell
cd C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest
mvn spring-boot:run
```

---

*Sessione chiusa 2026-07-22.*
