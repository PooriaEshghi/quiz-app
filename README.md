# Spring Boot + React Practice

Monorepo di pratica: **job portal** (JWT, AI/Ollama, semantic search, speech-to-text) + **quiz app**, con frontend React.

## Struttura

```text
.
├── JOBPORTAL-1/                 # Frontend React (CRA) — porta 3000
├── microservizi/
│   ├── spring-boot-rest/        # Backend job portal — porta 8080
│   └── quizapp/                 # Backend quiz — porta 8081
├── docker/                      # Init SQL (es. DB quizapp)
├── docker-compose.yml           # Postgres/pgvector, Redis, Whisper, …
├── docs/                        # Roadmap e changelog
└── README.md
```

## Prerequisiti

- **Java 21**, **Maven** (wrapper `mvnw` incluso nei moduli)
- **Node.js 18+** e npm
- **Docker** (Postgres 5433, Redis, Whisper opzionali)
- **Ollama** (opzionale: chat + embedding AI) — `llama3.2:3b`, `nomic-embed-text`

## Avvio rapido

### 1. Infra

```powershell
docker compose up -d postgres
# opzionale:
# docker compose up -d redis whisper
```

### 2. Backend job portal (`:8080`)

```powershell
cd microservizi/spring-boot-rest
# OAuth Google (opzionale): copia example e inserisci il secret
# copy src\main\resources\application-local.yaml.example src\main\resources\application-local.yaml
.\mvnw.cmd spring-boot:run
```

### 3. Backend quiz (`:8081`)

```powershell
cd microservizi/quizapp
.\mvnw.cmd spring-boot:run
```

Swagger quiz: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)

### 4. Frontend

```powershell
cd JOBPORTAL-1
npm install
npm start
```

App: [http://localhost:3000](http://localhost:3000)

## Config e secret (importante)

| Cosa | Dove | Versionato? |
|------|------|-------------|
| OAuth Google **client-secret** | `application-local.yaml` o env `GOOGLE_CLIENT_SECRET` | **No** (gitignore) |
| JWT secret | `application.yaml` → `jwt.secret` | Sì (placeholder demo — **cambialo** in prod) |
| DB password demo | `application.yaml` / `docker-compose.yml` | Sì (solo pratica locale) |
| Env frontend | `JOBPORTAL-1/.env` | **No** — usa `.env.example` |

```powershell
# Backend OAuth
copy microservizi\spring-boot-rest\src\main\resources\application-local.yaml.example `
     microservizi\spring-boot-rest\src\main\resources\application-local.yaml
# poi edita client-secret

# Frontend (dopo refactor env; oggi le URL sono ancora in codice in parte)
copy JOBPORTAL-1\.env.example JOBPORTAL-1\.env
```

**Non committare mai:** `.env`, `application-local.yaml`, chiavi API, token.

## Documentazione

| Doc | Argomento |
|-----|-----------|
| [docs/roadmap-frontend-refactor.md](docs/roadmap-frontend-refactor.md) | Refactor FE (httpClient, feature folders) |
| [docs/roadmap-jwt.md](docs/roadmap-jwt.md) | JWT |
| [docs/roadmap-spring-ai.md](docs/roadmap-spring-ai.md) | Spring AI / Ollama / semantic |
| [docs/roadmap-speech-to-text-student.md](docs/roadmap-speech-to-text-student.md) | Speech → student draft |
| [microservizi/quizapp/docs/roadmap-microservizi.md](microservizi/quizapp/docs/roadmap-microservizi.md) | Split microservizi quiz |

Changelog per sessione in `docs/changelog-*.md`.

## Porte

| Servizio | Porta |
|----------|-------|
| React | 3000 |
| spring-boot-rest | 8080 |
| quizapp | 8081 |
| Postgres (host) | 5433 |
| Redis | 6379 |
| Whisper ASR | 9000 |
| Ollama | 11434 |

## Git — primo push

```powershell
# (già preparato in locale se hai seguito setup del repo)
git remote add origin https://github.com/<USER>/<REPO>.git
git branch -M main
git push -u origin main
```

## Licenza / uso

Progetto di **pratica personale**. Credenziali e secret in repo sono solo per demo locale: non riusarli in produzione.
"# quiz-app" 
