# Changelog — 2026-07-15

Riepilogo della sessione. Progetto: `spring-boot-rest` (backend). Temi trattati:
completamento OpenAPI, AOP (didattica + audit), OWASP Top 10, Spring Security.

> **Vincolo di progetto:** progetto personale → solo librerie open-source da
> **Maven Central**, nessun registry aziendale. Vedi `roadmap-openapi-swagger.md`.

---

## 1. Fix minori + Fase 4 OpenAPI

- **`pom.xml`**: rimossa la dipendenza `org.postgresql:postgresql` **duplicata**.
- **`JobRestController`**:
  - `GET /jobs/{id}` inesistente ora ritorna **404** (prima 200 con body vuoto):
    il metodo ritorna `ResponseEntity<JobPost>` → `ResponseEntity.notFound()` quando
    il service restituisce `null`.
  - **Fase 4 OpenAPI**: annotato con `@Tag` (classe), `@Operation` (tutti gli
    endpoint), `@ApiResponses` (200/404) su `getJob`.
- Aggiornato `roadmap-openapi-swagger.md` (Fase 4 e fix marcati ✅).
- Verifica: `mvn -o compile` → **BUILD SUCCESS**.

## 2. AOP — Aspetti didattici e di audit

Dettaglio completo in **`roadmap-aop.md`**.

- **`aspect/DemoAspect.java`** (nuovo, **didattico**): un advice per ogni tipo
  (`@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`) sui metodi
  del package `service`, ciascuno con prefisso di log dedicato per vedere l'ordine
  di esecuzione. Ha `@Order(1)` (strato più esterno). Volutamente rumoroso.
- **`aspect/AuditAspect.java`** (nuovo, **realistico**): audit trail delle
  operazioni di scrittura (create/update/delete). Usa **composizione di pointcut**
  (`creates() || updates() || deletes()`) e solo `@AfterReturning` (successo) +
  `@AfterThrowing` (fallimento). Logger dedicato `"AUDIT"`.
- `aspect/LoggingAspect.java` (preesistente): `@Around` per il timing, invariato.
- Verificato a runtime: l'ordine dei tre aspetti sullo stesso metodo segue il
  modello "a cipolla" (esterno entra prima / esce per ultimo), governato da `@Order`.

## 3. OWASP Top 10 (2021) — analisi (solo documentale)

Spiegate le 10 categorie e mappate sul progetto (vedi PDF `OWASP_Top_10.pdf` in
Downloads dell'utente). Voci più rilevanti per il progetto: #5 Misconfiguration
(Swagger/log SQL in prod), #2 Cryptographic (password DB in chiaro), #9 Logging
(già coperto in parte dall'`AuditAspect`), #1/#7 (rilevanti con l'aggiunta del login).

## 4. Hardening OWASP #2/#5 — ESPLORATO E POI ANNULLATO

- Era stato modificato `application.yaml` per leggere le credenziali da variabili
  d'ambiente (`${DB_PASSWORD}` senza default) ed era stato creato
  `application-prod.yaml` (Swagger off, `show-sql: false`, `ddl-auto: validate`).
- Ha causato fallimenti d'avvio quando `DB_PASSWORD` non era impostata nella shell
  (placeholder non risolto) → **ripristinato lo stato precedente** su richiesta:
  `application.yaml` ha di nuovo la password in chiaro, `application-prod.yaml`
  eliminato. **Da riprendere** con l'approccio `application-local.yaml` non versionato.

## 5. Spring Security — HTTP Basic + utenti in-memory

Dettaglio completo in **`roadmap-spring-security.md`**.

- **`pom.xml`**: aggiunta `spring-boot-starter-security`.
- **`config/SecurityConfig.java`** (nuovo): `@EnableWebSecurity` + tre `@Bean`:
  `SecurityFilterChain` (regole + HTTP Basic + CORS + CSRF off),
  `UserDetailsService` in-memory (`user`/`user123` USER, `admin`/`admin123` ADMIN+USER),
  `PasswordEncoder` (BCrypt).
- Regole: Swagger, demo SOAP (`/ws/**`, `/soap-test/**`) e GET su jobs/students
  pubblici; DELETE solo ADMIN; ogni altra scrittura autenticata.
- Verificato end-to-end via curl (200/401/403 come atteso).

## 6. Configurazione ambiente Claude Code

- Aggiunte regole permesso Maven (`Bash(mvn *)`, `Bash(./mvnw *)`, `Bash(mvnw *)`)
  in `.claude/settings.local.json` per non ripetere i prompt di conferma.

---

## Stato / note aperte

- **Avvio backend** (la password DB è nel file, nessuna variabile richiesta):
  ```powershell
  cd C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest
  mvn spring-boot:run
  ```
- Con Security attiva, le scritture dal **frontend React** richiedono l'header
  `Authorization: Basic ...` (altrimenti 401).
- Note minori ereditate: `ddl-auto: update` e password DB in chiaro (rimandati).
- **Possibili prossimi passi:** utenti su DB (JPA) + JWT per il frontend; hardening
  OWASP con `application-local.yaml`; serializzazione `Page` con `VIA_DTO`
  (warning `PageImpl` nei log).
