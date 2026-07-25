# Changelog — 2026-07-25

Riepilogo della sessione. Temi: **unwrap risposte API**, **roadmap refactoring frontend**.

---

## 1. Translator risposte Axios ✅

- **`JOBPORTAL-1/src/api/translator.js`** (nuovo):
  - `translateResponse(response)` → estrae solo `response.data` dall’envelope Axios
  - `withData(axiosPromise)` → await + unwrap
- **`questions-api.js`**: `getQuiz` usa `withData` → la page riceve l’array di domande, non `{ data, status, headers, config, request }`.

Motivazione: allineare il contratto delle API al payload di dominio (come già facevano in parte `posts-api` / `students-api` con `return response.data`).

---

## 2. Docs — roadmap refactoring ✅

- **`docs/roadmap-frontend-refactor.md`** (nuovo): roadmap incrementale per FE scalabile/flessibile.
  - Baseline e debito tecnico (URL hardcoded, pattern misti, cartelle piatte)
  - Architettura target (`config/`, `httpClient`, `features/*`, `shared/`)
  - Fasi 0–6: translator → httpClient/env → DX → feature folders → server-state → backend edge → qualità
  - Checklist sessioni A–D e definition of done
  - Link a `roadmap-microservizi.md`, `roadmap-jwt.md`, `roadmap-spring-ai.md`

---

## 3. Non fatto (prossima sessione) ⏳

Vedi **Fase 1** in `roadmap-frontend-refactor.md`:

- `config/env.js` + `.env.example`
- `api/httpClient.js` (instances + interceptors auth + unwrap)
- Migrazione di tutte le API su quel client
- Eliminazione di `localhost:8080` / `8081` hardcoded in `src/api/*`
