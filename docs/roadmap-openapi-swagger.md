# Roadmap — OpenAPI / Swagger UI (progetto di pratica)

Obiettivo: esporre la documentazione interattiva delle API REST (`/jobs`, `/students`, demo SOAP)
tramite **OpenAPI 3 + Swagger UI**, usando **springdoc-openapi**.

- **Progetto target:** `C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest`
- **Stack:** Spring Boot 4.1.0, Java 21, Maven, package base `com.eshghi.spring_boot_rest`
- **Data:** 2026-07-14

---

## ⚠️ VINCOLO DI PROGETTO (valido per tutto il progetto)

**Questo è un progetto PERSONALE: usare SOLO librerie open-source da repository PUBBLICI (Maven Central).**
**NON usare pacchetti/registry aziendali.**

- ✅ **Nexus aziendale RIMOSSO** da `~/.m2/settings.xml` il 2026-07-14 (mirror + profilo `system-deployer`
  + server). Backup dell'originale in `~/.m2/settings.xml.corporate-bak`. Ora Maven risolve da
  **Maven Central** (`https://repo.maven.apache.org/maven2`).
- `springdoc-openapi` **è** open-source pubblico → OK.
- Regola: non reintrodurre mirror/profili verso `http://oraengpdip02v20:8082` né altri registry aziendali.

---

## Fasi

### Fase 1 — Dipendenza (`pom.xml`)  ✅ fatta e compilata
`springdoc-openapi` linea **3.0.x** (compatibile con Spring Boot 4 / Spring Framework 7 / Jackson 3).
NB: NON esiste una 4.x su Maven Central; l'ultima stabile è **3.0.3**. La versione NON è gestita dal
BOM di Spring Boot → va esplicitata.

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.3</version>
</dependency>
```

- [x] Dipendenza aggiunta al `pom.xml`
- [x] `mvn compile` OK: springdoc 3.0.3 + Jackson 3 scaricati da Maven Central

### Fase 2 — Config metadati (`config/OpenApiConfig.java`)  ✅ creata
Bean `OpenAPI` con titolo/versione/descrizione mostrati in cima a Swagger UI (opzionale).

- [x] `OpenApiConfig` con `@Bean OpenAPI apiInfo()`

### Fase 3 — Avvio e verifica  ✅ fatta e verificata (2026-07-17)
```powershell
cd C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest
mvn spring-boot:run
```

URL verificati:
- **Swagger UI:** http://localhost:8080/swagger-ui.html → `302` redirect a `/swagger-ui/index.html` (`200`)
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs → `200`

Checklist:
- [x] Swagger UI carica e l'OpenAPI JSON espone tutti i controller: `Jobs` (`/jobs*`),
  `students` (`/students*`), demo SOAP (`/soap-test*`, `/ws/ProtocolloSUAPWS`) + auth (`/login`,
  `/signup`, `/whoami`).
- [x] Titolo/versione/descrizione da `OpenApiConfig` visibili: *"Spring Boot REST - Practice API"*,
  `v1`, contatto `eshghi`.
- [x] "Try it out" su `GET /jobs` → `200`.
- [x] Fase 4 confermata a runtime: `GET /jobs/{id}` ha `summary` e risposte `200`/`404` nell'OpenAPI JSON.

> Avvio OK in ~8s con Postgres 18.4 su `localhost:5433`. Nota dai log: springdoc avvisa che
> `/v3/api-docs` e `/swagger-ui.html` sono abilitati di default → in produzione disabilitarli con
> `springdoc.api-docs.enabled=false` / `springdoc.swagger-ui.enabled=false` (cfr. hardening OWASP #5).

### Fase 4 (opzionale) — Annotazioni di documentazione  ✅ fatta
Arricchire gli endpoint con `@Operation`, `@ApiResponse`, `@Schema` per descrizioni più chiare.

- [x] `JobRestController` annotato: `@Tag` sulla classe, `@Operation` su tutti gli endpoint,
  `@ApiResponses` (200/404) su `GET /jobs/{id}`.

### Fix minori (dal changelog 2026-07-14)  ✅ fatti
- [x] Rimossa la dipendenza `org.postgresql:postgresql` **duplicata** nel `pom.xml`.
- [x] `GET /jobs/{id}` inesistente ora ritorna **404** (non più 200 con body vuoto): il metodo
  ritorna `ResponseEntity<JobPost>` → `ResponseEntity.notFound()` quando il service restituisce `null`.
- [x] `mvn -o compile` → **BUILD SUCCESS** dopo le modifiche.

---

## File toccati (riepilogo)
```
spring-boot-rest/
├── pom.xml                                          (Fase 1: +springdoc 4.0.3)
└── src/main/java/com/eshghi/spring_boot_rest/
    └── config/OpenApiConfig.java                    (Fase 2)
```

## Stato attuale
✅ **ROADMAP COMPLETA (2026-07-17).** Tutte le fasi 1–4 fatte, compilate e **verificate a runtime**.
springdoc 3.0.3 da Maven Central, Nexus aziendale rimosso. Backend avviato con successo
(`mvn spring-boot:run`, Postgres su `localhost:5433`): Swagger UI e OpenAPI JSON rispondono,
metadati da `OpenApiConfig` visibili, "Try it out" su `GET /jobs` OK, annotazioni Fase 4 confermate.
Nessuna fase aperta.
