# Roadmap — Refactoring frontend (scalabilità e flessibilità)

Obiettivo: rendere **`JOBPORTAL-1`** più scalabile e flessibile senza riscrivere l’app.
Focus: **client HTTP unico**, **config da ambiente**, **pattern risposta coerente**,
**struttura a feature**, stato server gestito in modo chiaro. Backend toccato solo se serve
allineamento (URL, gateway, versioning).

- **Frontend target:** `JOBPORTAL-1/`
- **Backend correlati:**
  - `microservizi/spring-boot-rest/` → porta **8080** (jobs, students, auth, AI, speech)
  - `microservizi/quizapp/` → porta **8081** (questions / quiz)
- **Stack FE:** React 18 (CRA), axios, MUI, react-router-dom 6
- **Data avvio:** 2026-07-25
- **Vincolo:** open-source; niente rewrite completo; migrazione **incrementale** (feature per feature)

> **STATO (2026-07-25): ⏳ IN CORSO (fondazioni parziali).**  
> Fatto: `api/translator.js` + `questions-api` con unwrap di `response.data`.  
> Da fare: httpClient centrale, env, allineamento API, feature folders, server-state.

**Documenti collegati**

| Doc | Ruolo |
|-----|--------|
| `microservizi/quizapp/docs/roadmap-microservizi.md` | Split MS quiz + RTK (parallelo) |
| `docs/roadmap-jwt.md` | Auth JWT (backend ✅, FE interceptor già in `auth.js`) |
| `docs/roadmap-spring-ai.md` | AI / semantic search job portal |

---

## Concetto

```
PRIMA (stato tipico oggi)
  Page/Component ──► axios.get("http://localhost:8080/...") ──► AxiosResponse intera
                     URL hardcoded · unwrap a mano · try/catch duplicati

DOPO (target)
  Page ──► feature API (jobsApi) ──► httpClient (baseURL + interceptors)
                                        │
                    request:  Authorization Bearer
                    response: solo payload (data) via translator
                    error:    messaggio normalizzato + 401 → logout
```

**Principi fissi**

1. **Un posto** per regole HTTP (auth, unwrap, errori, timeout).
2. **Feature isolation** — `jobs` non importa da `students`.
3. **UI “stupida”** — JSX riceve props/hook; niente axios nei componenti presentational.
4. **Config da ambiente** — mai host di produzione/dev hardcoded in 6 file.
5. **Crescita per bisogno** — Redux/MS/gateway solo quando il monolite diventa scomodo.

---

## Stato attuale (baseline 2026-07-25)

### Cosa funziona

| Area | Dettaglio |
|------|-----------|
| Layer API | File per dominio: `posts-api`, `students-api`, `auth`, `ai-api`, `speech-api`, `questions-api` |
| Auth | JWT in `localStorage`; interceptor request + 401 in `auth.js` → `setupInterceptors()` da `AuthContext` |
| Translator | `api/translator.js` — `translateResponse` / `withData` |
| Quiz API | `getQuiz` usa `withData` → ritorna solo payload |
| Altre API | Molte già fanno `return response.data` (posts, students, ai parziale) |
| Backend | Layer controller → service → repo su entrambi i servizi |

### Debito tecnico

| Problema | Dove | Impatto |
|----------|------|---------|
| URL `localhost:8080` / `8081` ripetuti | 6 file in `src/api/*` | Deploy / Docker / altro host = ricerca globale |
| Nessun `axios.create` condiviso | ogni modulo importa `axios` | Interceptor e unwrap non unificati |
| Pattern risposta misti | `response.data` / `withData` / `const { data }` | Facile confondersi o rompere auth |
| Response interceptor no-op sul success | `auth.js`: `(response) => response` | Unwrap non centralizzato |
| Stato solo locale + `AuthContext` | pages Jobs/Students/Quiz | Difficile condividere cache e loading |
| Cartelle piatte | `api/`, `components/`, `pages/` | Cresce male oltre ~15 schermate |
| Logica + UI mescolate | es. `Jobs.jsx` | Difficile test e riuso |

### Mappa URL (oggi)

```
http://localhost:8080          → spring-boot-rest (auth, jobs, students, ai, speech)
http://localhost:8080/jobs
http://localhost:8080/students
http://localhost:8080/ai/...
http://localhost:8080/ai/speech
http://localhost:8081          → quizapp (/question/..., /quiz/...)
```

---

## Architettura target (frontend)

```text
JOBPORTAL-1/src/
├── app/                      # bootstrap: router, providers, store (se RTK/Query)
│   ├── App.jsx
│   └── providers.jsx
├── config/
│   └── env.js                # REACT_APP_* → API.main, API.quiz
├── api/                      # SOLO infrastruttura HTTP (non dominio)
│   ├── httpClient.js         # axios instances + interceptors
│   └── translator.js         # unwrap data (già presente)
├── features/
│   ├── auth/
│   │   ├── authApi.js
│   │   ├── AuthContext.jsx   # o slice
│   │   └── components/
│   ├── jobs/
│   │   ├── jobsApi.js
│   │   ├── components/
│   │   └── pages/JobsPage.jsx
│   ├── students/
│   ├── quiz/
│   └── speech/               # opzionale
├── shared/
│   ├── components/           # Navbar, layout, toast shell
│   ├── hooks/                # useAsync, useToast
│   └── utils/                # getApiErrorMessage
└── index.js
```

**Regola import:**  
`features/X` → può usare `api/*`, `config/*`, `shared/*`.  
`features/X` → **non** importa da `features/Y`.

---

## Fase 0 — Translator (baseline)  ✅ parziale

| Pezzo | Stato |
|-------|--------|
| `src/api/translator.js` | ✅ `translateResponse`, `withData` |
| `questions-api.getQuiz` | ✅ usa `withData` |
| Altri moduli API | ⏳ ancora pattern misti |
| Interceptor globale unwrap | ⏳ non attivo (evitato: romperebbe `const { data }`) |

**Done when:** documentato e usato almeno su quiz; regola “payload only” decisa per le fasi successive.

---

## Fase 1 — Config + httpClient (fondamenta)  ⏳

Obiettivo: **un solo posto** per base URL, auth header, unwrap e 401.

### 1.1 Ambiente

File `.env` / `.env.development` / `.env.production` (CRA: prefisso `REACT_APP_`):

```env
REACT_APP_API_URL=http://localhost:8080
REACT_APP_QUIZ_API_URL=http://localhost:8081
```

```js
// src/config/env.js
export const API = {
  main: process.env.REACT_APP_API_URL || "http://localhost:8080",
  quiz: process.env.REACT_APP_QUIZ_API_URL || "http://localhost:8081",
};
```

- Aggiungere `.env.example` in repo (senza segreti).
- Non committare override locali sensibili.

### 1.2 Client HTTP

```js
// src/api/httpClient.js (concept)
import axios from "axios";
import { API } from "../config/env";
import { translateResponse } from "./translator";

export const http = axios.create({ baseURL: API.main, timeout: 30000 });
export const quizHttp = axios.create({ baseURL: API.quiz, timeout: 30000 });

// request: Authorization da localStorage (token già "Bearer ...")
// response success: return translateResponse(response)  → solo data
// response error: 401 (non OAuth callback) → logout; reject con errore leggibile
```

| Azione | Note |
|--------|------|
| Spostare interceptor da `auth.js` | `setupInterceptors` registra su `http` (+ `quizHttp` se serve JWT) |
| Success → solo `data` | Poi **vietato** `const { data } = await http...` e `return response.data` |
| Error helper | `getApiErrorMessage` in `shared/utils/apiError.js` (logica già in `auth.extractErrorMessage`) |

### 1.3 Migrazione API (ordine consigliato)

| File attuale | Client | Note |
|--------------|--------|------|
| `posts-api.js` | `http` | path relativi `/jobs/...` |
| `students-api.js` | `http` | `/students/...` |
| `ai-api.js` | `http` | `/ai/...` |
| `speech-api.js` | `http` | timeout lungo (es. 180s) su chiamate STT |
| `auth.js` | `http` | login / whoami / oauth; togliere doppio unwrap |
| `questions-api.js` | `quizHttp` | già unwrap; solo baseURL |

**Done when:**

- [ ] Nessun `localhost:808x` letterale in `src/api/*`
- [ ] Tutte le API restituiscono **payload** (non `AxiosResponse`)
- [ ] Token e 401 gestiti solo da `httpClient`
- [ ] `npm start` + smoke: login, lista jobs, lista students, getQuiz

---

## Fase 2 — Consistenza e DX  ⏳

### 2.1 Errori e loading

- `shared/utils/apiError.js` — unifica messaggi backend/rete.
- `shared/hooks/useAsync.js` — `{ data, error, loading, execute }`.
- Toast / Snackbar riusabile (oggi sparso in Jobs e simili).

### 2.2 Routing e layout

- `AppLayout` (Navbar + outlet).
- `ProtectedRoute` basato su `isAuthenticated` / ruoli da `/whoami` (allineato a roadmap JWT FE).
- Lazy load route (`React.lazy`) per Jobs / Students / Quiz.

### 2.3 Page sottili

Pattern:

```text
JobsPage (container)     →  hook / API + stato
  JobSearchBar           →  solo props
  JobList / JobCard      →  solo props
  CreateJobForm          →  onSubmit / onCreated
```

**Done when:**

- [ ] Almeno `Jobs` e `QuizPage` senza axios diretto
- [ ] Errori utente non solo in `console.error`
- [ ] Route protette documentate (quali path richiedono login)

---

## Fase 3 — Feature folders  ⏳

Migrare senza big-bang: **una feature alla volta**.

| Feature | Spostare da | Priorità |
|---------|-------------|----------|
| `features/jobs` | `posts-api`, CreateJob, JobCard, Search, Jobs page | Alta (dominio core) |
| `features/quiz` | `questions-api`, QuizPage | Alta (in evoluzione) |
| `features/students` | `students-api`, Students, chart, speech draft | Media |
| `features/auth` | `auth.js`, AuthContext, Auth, OAuthCallback | Media (dopo httpClient) |

`src/api/` resta solo **httpClient + translator**.  
Export pubblici via `features/<name>/index.js`.

**Done when:**

- [ ] `features/jobs` e `features/quiz` isolati
- [ ] Import cross-feature assenti (o solo tramite eventi/callback di page)

---

## Fase 4 — Server state (cache e refetch)  ⏳

Scegliere **uno** stack (non entrambi all’inizio):

| Opzione | Quando preferirla |
|---------|-------------------|
| **TanStack Query (React Query)** | Poco boilerplate, ideale se non serve Redux globale |
| **RTK Query** | Se già introduci Redux Toolkit (roadmap quiz MS / store `questions`) |

Candidati alle query:

- lista job + semantic/keyword
- students paginati + chart
- questions / quiz session

Mutations: create/update/delete → `invalidateQueries` / tag invalidation.

**Auth e UI locale** restano Context (o slice leggero), non “tutto in Redux”.

**Done when:**

- [ ] Lista jobs con cache e refetch dopo create/delete
- [ ] Loading/error standard dal layer query
- [ ] Decisione documentata: React Query **oppure** RTK Query

> Nota: `roadmap-microservizi.md` prevede RTK per quiz — se si adotta RTK Query si allinea;  
> se si adotta solo React Query, aggiornare quella roadmap di conseguenza.

---

## Fase 5 — Backend / edge (allineamento, non rewrite)  ⏳

Solo se il FE multi-origin diventa scomodo:

| Step | Descrizione |
|------|-------------|
| Path versionati | es. `/api/v1/jobs` (opzionale, breaking → coordinare FE) |
| Proxy dev CRA | `package.json` `"proxy"` o setupProxy verso 8080 (e path quiz) |
| Nginx / gateway | Un solo origin in prod (come roadmap MS quiz :8765) |
| DTO stabili | Non esporre dettagli interni JPA se il contratto FE è fragile |
| OpenAPI | Già in roadmap dedicata; utile per documentare il contratto post-refactor |

**Non in scope di questa roadmap:** spezzare `spring-boot-rest` in microservizi.  
Il split **quiz** resta in `roadmap-microservizi.md`.

**Done when:**

- [ ] In dev/prod il FE può puntare a 1 o 2 base URL solo via env
- [ ] Nessuna dipendenza hard-coded da porte nel codice React

---

## Fase 6 — Qualità  ⏳

| Area | Minimo utile |
|------|----------------|
| Test | smoke su `translator` + 1–2 test API mockate; 1 test component critico |
| Lint | regole import (feature isolation) se/when tooling lo permette |
| Docs | questo file aggiornato a ogni fase chiusa; changelog giornaliero se sessione lunga |
| Checklist PR | “niente URL hardcoded”, “payload only”, “no axios in presentational” |

---

## Checklist operativa (ordine sessioni)

### Sessione A — Fase 1 (must)

1. Creare `config/env.js` + `.env.example`
2. Creare `api/httpClient.js` (instances + interceptors + unwrap)
3. Migrare `posts-api` e `students-api`
4. Migrare `auth.js` (rimuovere setup interceptor duplicato; tenere API login/oauth)
5. Migrare `ai-api`, `speech-api`, `questions-api`
6. Smoke manuale end-to-end

### Sessione B — Fase 2

7. `apiError` + `useAsync` (o equivalente)
8. Page Jobs / Quiz “sottili”
9. ProtectedRoute se ancora mancante

### Sessione C — Fase 3–4

10. Cartella `features/jobs` + `features/quiz`
11. Introdurre React Query **o** RTK Query su jobs (poi quiz)

### Sessione D — opzionale

12. Proxy/gateway, test, polish

---

## Esempi target (dopo Fase 1)

### API jobs (sottile)

```js
// features/jobs/jobsApi.js  (o api/posts-api.js durante migrazione)
import { http } from "../../api/httpClient";

export const fetchInitialPosts = () => http.get("/jobs");
export const createJobPost = (jobPost) => http.post("/jobs/insert", jobPost);
export const fetchPostsBySemantic = (query, topK = 10) =>
  http.get("/jobs/semantic", { params: { q: query, topK } });
```

### API quiz

```js
// features/quiz/questionsApi.js
import { quizHttp } from "../../api/httpClient";

export const getQuiz = () => quizHttp.get("/question/allQuestions");
```

### Page

```js
const data = await getQuiz(); // data === array di domande, non envelope Axios
setQuestions(data);
```

---

## Anti-pattern da evitare

| Evitare | Preferire |
|---------|-----------|
| `axios.get("http://localhost:8080/...")` sparso | `http.get("/jobs")` + env |
| `return response` (envelope) dalle API di dominio | payload only |
| Interceptor unwrap **e** `return response.data` | una sola unwrap layer |
| Context gigante per liste server | Query cache / RTK Query |
| Import `features/jobs` → `features/students` | shared o composizione in page |
| Microservizi FE “per file” prematuri | feature folder nel monolite React |

---

## Definition of Done (refactor “base” completo)

Si considera chiusa la **linea base scalabile** quando:

1. Config env + due client (`http`, `quizHttp`) operativi  
2. Tutte le chiamate API passano dal client (auth inclusa)  
3. Ogni funzione API restituisce solo dati utili al dominio  
4. Almeno jobs + quiz organizzati a feature  
5. Una strategia di server-state scelta e usata su almeno un dominio  
6. Questa roadmap aggiornata con ✅ sulle fasi chiuse  

---

## Changelog di questa roadmap

| Data | Nota |
|------|------|
| 2026-07-25 | Creazione doc. Baseline: translator + getQuiz unwrap. Fasi 1–6 pianificate. |
