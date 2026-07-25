# Roadmap — Spring AI, Ollama, embedding (job portal)

Obiettivo: aggiungere capacità **LLM locali gratuite (Ollama)** e **ricerca semantica**
sui job del portale, senza API a pagamento, allineate allo stack esistente
(Spring Boot 4 + React `JOBPORTAL-1`).

- **Progetto target:** `C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest`
- **Frontend:** `C:\Practice-Project\Spring-boot-React-Practis\JOBPORTAL-1`
- **Stack:** Spring Boot 4.1.0, Java 21, Spring AI **2.0.0**, Ollama, PostgreSQL, React (CRA)
- **Data avvio:** 2026-07-22
- **Vincolo:** solo librerie open-source da Maven Central; LLM preferibilmente **on-prem** (Ollama)

> **STATO (2026-07-22, fine giornata): fasi 1–6 implementate e compilate.**  
> Verifica runtime completa (reindex + search + genera descrizione) da rifare a macchina
> riposata con Ollama + `nomic-embed-text` + `llama3.2:3b` attivi.

---

## Concetto

```
Chat / generazione testo          →  ChatClient + Ollama (llama3.2:3b)
Ricerca per significato           →  EmbeddingModel + cosine (nomic-embed-text)
Dati job aggiornati               →  DB + re-index su create/update/delete
Fine-tuning                       →  NON in scope (prima prompt/RAG/tools)
```

```
React CreateJob ──POST /ai/jobs/describe──► AiService ──► Ollama chat
React Search    ──GET  /jobs/semantic?q=──► JobSemanticService ──► embed + cosine
Job insert/update/delete ─────────────────► index / remove embedding
```

---

## Fase 1 — Dipendenze Spring AI (`pom.xml`)  ✅

- BOM `spring-ai-bom` **2.0.0**
- Starter: `spring-ai-starter-model-ollama` (chat + embedding)
- (Rimossa/evitata dual-config confusa OpenAI+Ollama: path nativo Ollama)

---

## Fase 2 — Config Ollama (`application.yaml`)  ✅

```yaml
spring:
  ai:
    model:
      chat: ollama
      embedding: ollama
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3.2:3b
          temperature: 0.7
      embedding:
        options:
          model: nomic-embed-text
```

Prerequisiti host:

```powershell
ollama pull llama3.2:3b
ollama pull nomic-embed-text
# API: http://localhost:11434
```

---

## Fase 3 — Generazione / riassunto job (LLM)  ✅

| Pezzo | File / endpoint |
|---|---|
| Service | `service/AiService.java` — `generateJobDescription`, `summarizeJob` |
| Controller | `controller/AiController.java` |
| POST describe | `POST /ai/jobs/describe` body `{ profile, techStack, years }` → `{ description }` |
| GET summary | `GET /ai/jobs/{id}/summary` → `{ summary }` |
| Security | `GET/POST /ai/**` permitAll in **dev** (in prod autenticare) |

Frontend:

| Pezzo | File |
|---|---|
| API | `JOBPORTAL-1/src/api/ai-api.js` |
| Genera descrizione | `CreateJob.jsx` — bottone **Genera con AI** |
| Riassunto su card | `Search.jsx` + `JobCard.jsx` — **Riassunto AI** per `postId` |

---

## Fase 4 — Embedding e ricerca semantica  ✅

Scelta didattica: **niente pgvector** (estensione Postgres).  
Vettori salvati come **JSON TEXT** in tabella `job_embedding`; similarità **cosine in Java**.  
Adeguato a centinaia/migliaia di job; per volumi grandi → migrare a pgvector.

| Pezzo | File |
|---|---|
| Entity | `model/JobEmbedding.java` (postId 1:1, sourceText, embeddingJson) |
| Repo | `repo/JobEmbeddingRepo.java` |
| Service | `service/JobSemanticService.java` — index, remove, search, reindexAll |
| JobService | index su add/update, remove su delete |
| API search | `GET /jobs/semantic?q=...&topK=10` |
| API reindex | `POST /jobs/semantic/reindex` → `{ indexed, embeddingCount }` |
| Security | reindex permitAll in **dev** |

Frontend:

| Pezzo | File |
|---|---|
| API | `posts-api.js` — `fetchPostsBySemantic`, `reindexJobEmbeddings` |
| UI | `SearchBoxJob.jsx` — toggle Semantica / Keyword + **Reindex AI** |
| Page | `Jobs.jsx` — wiring search + toast |

### Note tecniche

- `@Transactional` / `@Transactional(readOnly = true)` su metodi semantic service  
  (confini sessione JPA e write coerenti). Vedi spiegazione in sessione 2026-07-22.
- `ObjectMapper` **non** iniettato come bean (Boot 4): istanza locale in `JobSemanticService`
  (fix crash startup *Parameter 3 … ObjectMapper*).
- Index best-effort: se Ollama embedding è down, create/update job **non** falliscono
  (solo log warn).

---

## Fase 5 — Fix UI / allineamento API  ✅

- `JobCard` / `Search`: props AI collegate; summary **per postId**
- `ai-api.js`: base URL CRA (`localhost:8080`), path allineati al backend
- Security: `POST /ai/**` (non solo `/ai` esatto)

---

## Fase 6 — Documentazione  ✅ (questa roadmap + changelog odierno)

- `docs/roadmap-spring-ai.md` (questo file)
- `docs/changelog-2026-07-22.md`

---

## Fase 7 — Hardening e next (da fare)

- [ ] **Runtime checklist** a inizio prossima sessione:
  1. Ollama up + due modelli pullati  
  2. `mvn spring-boot:run`  
  3. `POST /jobs/semantic/reindex`  
  4. `GET /jobs/semantic?q=backend%20java`  
  5. Genera con AI da CreateJob  
- [ ] **Auth su AI in prod**: togliere `permitAll` su `/ai/**` e reindex; solo JWT  
- [ ] **Secret / config**: non versionare password DB; env vars  
- [ ] **pgvector** (opzionale): se i job crescono molto  
- [ ] **Match student ↔ job** via stesso embedding (opzionale)  
- [ ] **Test automatici** mock di `EmbeddingModel` / `ChatClient`  
- [ ] Fine-tuning: **non prioritario** (prompt + embedding bastano al portale)

---

## Checklist avvio rapido (prossima sessione)

```powershell
# 1) Ollama
ollama list
ollama pull llama3.2:3b
ollama pull nomic-embed-text

# 2) Backend (Postgres :5433)
cd C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest
mvn spring-boot:run

# 3) Reindex + smoke
# POST http://localhost:8080/jobs/semantic/reindex
# GET  http://localhost:8080/jobs/semantic?q=java%20spring&topK=5
# POST http://localhost:8080/ai/jobs/describe
#      {"profile":"Junior Java","techStack":"Java, Spring","years":2}

# 4) Frontend
cd C:\Practice-Project\Spring-boot-React-Practis\JOBPORTAL-1
npm start
```

---

## Riferimenti sessione

| Tema | Dove |
|---|---|
| Changelog giornata | `changelog-2026-07-22.md` |
| JWT (preesistente) | `roadmap-jwt.md` |
| OpenAPI | `roadmap-openapi-swagger.md` |
| Docs Spring AI | https://docs.spring.io/spring-ai/reference/ |
| Ollama | https://ollama.com |
