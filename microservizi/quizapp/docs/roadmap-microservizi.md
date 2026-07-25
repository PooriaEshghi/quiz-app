# Roadmap — QuizApp (microservizi + frontend RTK)

Documento vivo del percorso **Quiz**.  
Aggiornato: **2026-07-24** (chiusura sessione).

---

## Stato al 2026-07-24

### Fatto ✅

| Area | Dettaglio |
|------|-----------|
| Monolitico `quizapp` | Spring Boot 4.1 / Java 21, porta **8081** |
| Layer backend | model / repo / service / controller |
| API Question | `GET /allQuestions`, `/category/{c}`, `/{id}`, `POST /add`, `DELETE /{id}` |
| API Quiz | `POST /create`, `GET /get/{id}`, `POST /submit/{id}`, `GET /all` |
| DTO | `QuestionWrapper` (no rightAnswer), `Response` |
| OpenAPI | Swagger UI su `/swagger-ui.html` |
| Seed | 10 domande demo (profile non-test) |
| Test | `@SpringBootTest` + H2 profile `test` |
| Roadmap / assessment | split MS valutato: dominio OK, manca infra Eureka/GW/Feign |
| SQL seed esterno | `question-table-data.sql` (colonna `difficultylevel`) |

### Non fatto (prossima sessione) ⏳

| Area | Dettaglio |
|------|-----------|
| Split microservizi | Eureka + question-service + quiz-service + gateway |
| Frontend quiz | app React dedicata **o** sezione in JOBPORTAL-1 |
| **Redux Toolkit** | store globale `questions` (+ quiz/session) |
| Allineamento schema | `difficulty_level` vs `difficultylevel` / DB `quizapp` vs `hibproject` |

### Note ambiente

- Postgres su **localhost:5433** (su questa macchina vince spesso Postgres Windows locale, non Docker).
- `spring-boot-rest` (job portal) resta **parallelo**, non entra nel percorso Quiz MS.
- JOBPORTAL-1 **non ha ancora** Redux Toolkit (`package.json` senza `@reduxjs/toolkit` / `react-redux`).

---

## Architettura target

```text
  ┌──────────────────────────────────────────────────────────┐
  │  Frontend React + Redux Toolkit                          │
  │  slices: questions | quiz | (auth opz.)                  │
  └───────────────────────────┬──────────────────────────────┘
                              │ HTTP
                    ┌─────────▼─────────┐
                    │   API Gateway     │  :8765
                    └─────────┬─────────┘
                              │
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
       question-svc      quiz-svc        Eureka
          :8082            :8083          :8761
              │               │
              ▼               ▼
         questiondb        quizdb
```

Monolitico attuale (`quizapp` :8081) = riferimento da splittare, non da “convertire in-place”.

---

## Fase 0 — Monolitico (CHIUSO)

Un unico Spring Boot app (`com.pooria.quizapp`):

| Layer | Contenuto |
|-------|-----------|
| Model | `Question`, `Quiz`, `QuestionWrapper`, `Response` |
| Repo | `QuestionRepo`, `QuizRepo` |
| Service | `QuestionService`, `QuizService` |
| Controller | `/question/**`, `/quiz/**` |

**Avvio:**

```powershell
# DB: CREATE DATABASE quizapp;  (una tantum su Postgres :5433)
cd microservizi/quizapp
.\mvnw.cmd spring-boot:run
# Swagger → http://localhost:8081/swagger-ui.html
```

**Import SQL opzionale (hibproject):**

```powershell
$env:PGPASSWORD = "pooria84"
psql -h localhost -p 5433 -U postgres -d hibproject -f "C:\Users\poori\Downloads\question-table-data.sql"
```

> Attenzione: lo SQL usa colonna `difficultylevel`; l’entity JPA mappa tipicamente `difficulty_level`. Allineare prima di mescolare seed SQL + Hibernate.

---

## Fase 1 — Split microservizi (PROSSIMA)

| Servizio | Porta | Responsabilità |
|----------|-------|----------------|
| `service-registry` (Eureka) | 8761 | Discovery |
| `question-service` | 8082 | CRUD domande, generate random, score |
| `quiz-service` | 8083 | Quiz con `List<Integer> questionIds`, client HTTP verso question-service |
| `api-gateway` | 8765 | Routing unico (CORS solo qui) |

### API da aggiungere in question-service (interne / gateway)

```http
GET  /question/generate?category=Java&numQ=5
GET  /question/getQuestions?ids=1,2,3
POST /question/getScore          # body: List<Response> → int
```

### Redesign modello Quiz (obbligatorio per lo split)

```text
PRIMA (monolite):  Quiz @ManyToMany List<Question>
DOPO  (MS):        Quiz { id, title, List<Integer> questionIds }
```

### Ordine implementazione

1. Scaffold `service-registry` + registrazione Eureka  
2. Estrarre `question-service` (copia package Question + endpoint generate/score)  
3. Estrarre `quiz-service` + Feign/WebClient  
4. `api-gateway` routes `/question/**`, `/quiz/**`  
5. DB separati `questiondb` / `quizdb`  
6. Spegnere monolitico o tenerlo solo come riferimento  

---

## Fase 2 — Frontend + Redux Toolkit (pianificato)

Obiettivo: **stato globale** per questions (e flusso quiz), non prop-drilling.

### Dove

Preferenza da decidere in sessione successiva:

| Opzione | Pro | Contro |
|---------|-----|--------|
| **A.** Nuova app `microservizi/quiz-frontend` | Isolata, chiara per learning MS | Due frontend |
| **B.** Sezione Quiz in `JOBPORTAL-1` | Un solo React | Mescola job portal e quiz |

**Raccomandato per learning:** **A** — frontend quiz dedicato che parla col gateway.

### Dipendenze (quando si implementa)

```bash
npm install @reduxjs/toolkit react-redux
# già presente di solito: axios, react-router-dom
```

### Struttura store proposta

```text
src/
  app/
    store.js                 # configureStore
  features/
    questions/
      questionsSlice.js      # list, selected, filters, status, error
      questionsApi.js        # axios → /question/*
      QuestionsList.jsx
      QuestionForm.jsx
    quiz/
      quizSlice.js           # currentQuiz, answers, score
      quizApi.js             # create / get / submit
      QuizPlay.jsx
      QuizResult.jsx
  pages/
    QuestionsPage.jsx
    QuizPage.jsx
```

### `questions` slice (bozza)

```js
// features/questions/questionsSlice.js
import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { fetchAllQuestions, addQuestion } from './questionsApi';

export const loadQuestions = createAsyncThunk(
  'questions/loadAll',
  async () => fetchAllQuestions()
);

export const createQuestion = createAsyncThunk(
  'questions/create',
  async (question) => addQuestion(question)
);

const questionsSlice = createSlice({
  name: 'questions',
  initialState: {
    items: [],
    filterCategory: null,
    status: 'idle', // idle | loading | succeeded | failed
    error: null,
  },
  reducers: {
    setFilterCategory(state, action) {
      state.filterCategory = action.payload;
    },
    clearQuestions(state) {
      state.items = [];
      state.status = 'idle';
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(loadQuestions.pending, (s) => { s.status = 'loading'; })
      .addCase(loadQuestions.fulfilled, (s, a) => {
        s.status = 'succeeded';
        s.items = a.payload;
      })
      .addCase(loadQuestions.rejected, (s, a) => {
        s.status = 'failed';
        s.error = a.error.message;
      })
      .addCase(createQuestion.fulfilled, (s, a) => {
        s.items.push(a.payload);
      });
  },
});

export const { setFilterCategory, clearQuestions } = questionsSlice.actions;
export default questionsSlice.reducer;
```

### Alternative RTK Query (opzionale, fase 2b)

Se si preferisce cache server-driven:

```js
// createApi + fetchBaseQuery verso gateway
// endpoints: getAllQuestions, getByCategory, addQuestion
```

RTK Query riduce boilerplate per `questions`; lo slice classico resta utile per **UI state** (filtri, domanda selezionata, wizard quiz).

### Store wiring

```js
// app/store.js
import { configureStore } from '@reduxjs/toolkit';
import questionsReducer from '../features/questions/questionsSlice';
import quizReducer from '../features/quiz/quizSlice';

export const store = configureStore({
  reducer: {
    questions: questionsReducer,
    quiz: quizReducer,
  },
});
```

```jsx
// index.js
import { Provider } from 'react-redux';
import { store } from './app/store';
// <Provider store={store}><App /></Provider>
```

### Checklist frontend

- [ ] Scaffold React (CRA/Vite) o cartella in monorepo  
- [ ] Install `@reduxjs/toolkit` + `react-redux`  
- [ ] `questionsSlice` + thunks (list / add / by category)  
- [ ] `quizSlice` (create quiz, answers map, submit score)  
- [ ] UI lista domande + form add  
- [ ] UI play quiz + risultato  
- [ ] Base URL env: monolitico `http://localhost:8081` → poi gateway `http://localhost:8765`  
- [ ] CORS già ok monolitico (`localhost:3000`); con MS solo sul gateway  

---

## Fase 3 — Hardening (opzionale)

- Resilience4j (circuit breaker quiz → question)  
- JWT / security condivisa  
- Config server / env Docker Compose stack completo  
- Test integrazione Gateway + 2 service  

---

## Checklist pre-split (da assessment)

| Item | Stato |
|------|--------|
| Bounded context Question / Quiz | ✅ |
| DTO senza rightAnswer | ✅ |
| API monolitiche stabili | ✅ |
| Redesign Quiz → questionIds | ⏳ |
| Endpoint generate / getScore | ⏳ |
| Eureka + Gateway + Feign | ⏳ |
| Schema colonna difficulty* | ⏳ |
| Redux Toolkit questions | ⏳ |

---

## Prossima sessione — ordine di lavoro suggerito

1. **Allineare DB/schema** (`difficultylevel` + quale database)  
2. **Scaffold MS** (Eureka → question → quiz → gateway) **oppure**  
3. **Frontend + RTK** su monolitico `:8081` (più veloce per vedere UI), poi puntare al gateway  
4. Idealmente: RTK sul monolitico **in parallelo** allo scaffold MS (frontend non blocca lo split)

---

## Perché monolitico prima

1. Dominio e API stabili prima del network split  
2. Codice copiabile in due jar  
3. Seed e Swagger già validati  
4. Frontend RTK può parlare subito con `:8081` senza aspettare Eureka  

---

## Sessione 2026-07-24 — chiusura

**Completato oggi**

- Implementazione monolitico quizapp (Question + Quiz)  
- Config Postgres, seed, OpenAPI, test H2  
- Roadmap + assessment readiness microservizi  
- Comando `psql` per seed SQL documentato  
- Roadmap estesa con **Redux Toolkit** (questions slice, quiz slice, checklist)

**Rimandato a domani / prossima volta**

- Scaffold microservizi (Eureka, question-service, quiz-service, gateway)  
- Implementazione concreta Redux Toolkit + UI  
- Allineamento colonna difficulty / multi-DB  

**Comando ripresa rapida**

```powershell
cd C:\Practice-Project\Spring-boot-React-Practis\microservizi\quizapp
.\mvnw.cmd spring-boot:run
# → http://localhost:8081/swagger-ui.html
```
