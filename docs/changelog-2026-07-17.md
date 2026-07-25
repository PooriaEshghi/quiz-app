# Changelog — 2026-07-17

Riepilogo della sessione. Progetto: `spring-boot-rest` (backend). Temi:
completamento verifica OpenAPI (Fase 3) e **implementazione JWT** sul metodo `/login`.

> **Vincolo di progetto:** progetto personale → solo librerie open-source da
> **Maven Central**, nessun registry aziendale. Vedi `roadmap-openapi-swagger.md`.

---

## 1. OpenAPI / Swagger — Fase 3 verificata a runtime ✅

Avviato il backend (`mvn spring-boot:run`, Postgres 18.4 su `localhost:5433`) e verificati
via HTTP i tre endpoint della checklist:

| Controllo | Esito |
|---|---|
| `GET /v3/api-docs` | **200** |
| `GET /swagger-ui.html` | **302** → `/swagger-ui/index.html` (**200**) |
| Metadati da `OpenApiConfig` | *"Spring Boot REST - Practice API"*, `v1`, contatto `eshghi` |
| Controller esposti | Jobs, students, SOAP (`/soap-test*`, `/ws/...`) + auth (`/login`, `/signup`, `/whoami`) |
| "Try it out" `GET /jobs` | **200** |
| Annotazioni Fase 4 | `GET /jobs/{id}` con `summary` + risposte `200`/`404` |

- `roadmap-openapi-swagger.md` aggiornata: **Fase 3 ✅**, "Stato attuale" → **roadmap completa**.
- Nota dai log: springdoc avvisa che `/v3/api-docs` e `/swagger-ui.html` sono ON di default →
  in produzione disabilitare (`springdoc.api-docs.enabled=false` / `springdoc.swagger-ui.enabled=false`).
  Si lega all'hardening **OWASP #5**.

## 2. JWT — autenticazione con token sul `/login` ✅

Scelte: **jjwt** (`io.jsonwebtoken`) + firma **HMAC** (segreto condiviso). Dettaglio completo e
sequenza in **`roadmap-jwt.md`**. Codice scritto manualmente dall'utente, step by step.

File nuovi/modificati:

- **`pom.xml`**: aggiunte 3 dipendenze jjwt `0.12.6` (`jjwt-api` compile, `jjwt-impl` +
  `jjwt-jackson` runtime). Scaricate da Maven Central (verificato in `.m2`).
- **`application.yaml`**: blocco `jwt` a **livello radice** (`jwt.secret`, `jwt.expiration-ms: 3600000`).
  Fix: inizialmente era annidato sotto `spring:` → sarebbe stato `spring.jwt.*`, non leggibile come `${jwt.*}`.
- **`security/JwtService.java`** (nuovo): `generateToken(username, roles)`, `extractUsername`,
  `extractRoles`, `isTokenValid`, helper privato `parseClaims`. Chiave HMAC da
  `Keys.hmacShaKeyFor(secret.getBytes(UTF_8))`. API jjwt 0.12.x (`.subject()`, `.expiration()`,
  `.signWith(key)`, `Jwts.parser().verifyWith(key)...parseSignedClaims`). Segreto lungo (≥48 byte)
  → jjwt seleziona **HS384**.
- **`service/AppUserService.java`**: aggiunto `authenticate(username, password)` che carica lo
  `UserDetails` e confronta la password con `passwordEncoder.matches` (mai `equals`: BCrypt ha il
  salt); in caso di successo ritorna un `UsernamePasswordAuthenticationToken` autenticato, altrimenti
  `BadCredentialsException`. **Approccio manuale** → non serve il bean `AuthenticationManager`.
- **`controller/LoginRequest.java`** (nuovo): `record LoginRequest(String username, String password)`.
- **`controller/AuthController.java`**: iniettato `JwtService`; `/login` riscritto — autentica,
  estrae username/ruoli dall'`Authentication`, genera il token, ritorna `{ "token": "..." }`.
  **`/whoami` NON toccato** (obiettivo iniziale): ora l'`Authentication` glielo fornisce il filtro JWT.
- **`security/JwtAuthenticationFilter.java`** (nuovo): `extends OncePerRequestFilter`. Legge
  `Authorization: Bearer <token>`, valida, e popola il `SecurityContext` con
  `SimpleGrantedAuthority` (ruoli già `ROLE_*` nel token → **niente** `.roles()` che raddoppierebbe
  il prefisso). Import `jakarta.servlet.*` (non `javax`). `filterChain.doFilter` sempre chiamato.
- **`config/SecurityConfig.java`**: sessione `STATELESS`, `.addFilterBefore(jwtFilter,
  UsernamePasswordAuthenticationFilter.class)`, `POST /login` aggiunto a `permitAll`. `httpBasic`
  lasciato attivo (transizione).

### Test end-to-end (curl) — tutti verdi
1. `POST /signup` (`jwttest`/ADMIN) → **200**
2. `POST /login` corretto → **token JWT** (`{"sub":"jwttest","roles":["ROLE_ADMIN"],...}`)
3. `GET /whoami` senza token → **401**
4. `GET /whoami` con `Bearer` → **200** `{"roles":["ROLE_ADMIN"],"username":"jwttest"}`
5. `POST /login` password errata → **401**
6. token manomesso → **401**

### Postman
- **`docs/jwt-auth.postman_collection.json`** (nuovo): signup → login (script in *Tests* che salva
  il token nella collection variable `{{token}}`) → whoami con `Bearer {{token}}` → casi 401.

---

## Stato / da fare (prossima sessione)

- **Frontend `JOBPORTAL-1`** (React): integrazione JWT **NON iniziata** (esplorazione interrotta).
  Da fare: pagina/flusso di login che chiama `POST /login`, salva il token, e lo invia come
  `Authorization: Bearer` su tutte le chiamate protette (interceptor axios / wrapper fetch);
  gestire scadenza token (401 → redirect al login). Vedi `roadmap-jwt.md` §Frontend.
- **Pulizia**: `SecurityConfig` ha import inutilizzati (`User`, `UserDetails`,
  `InMemoryUserDetailsManager`) residui della vecchia config in-memory → rimuovibili.
- **Hardening**: spostare `jwt.secret` fuori dal file versionato (`application-local.yaml` / env var),
  insieme alla password DB (OWASP #2/#5, tentativo precedente annullato — vedi changelog 2026-07-15).
- **Opzionale**: rimuovere `httpBasic` per un setup JWT-only; refresh token; ruoli multipli.
- **Avvio backend** (Postgres su `:5433` già attivo nei test):
  ```powershell
  cd C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest
  mvn spring-boot:run
  ```
