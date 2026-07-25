# Roadmap — Autenticazione JWT (progetto di pratica)

Obiettivo: sostituire il login basato su **HTTP Basic** con un flusso a **token JWT** sul metodo
`/login`, senza toccare `/whoami`. Codice scritto **manualmente**, step by step, con **jjwt** e firma
**HMAC**.

- **Progetto target:** `C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest`
- **Stack:** Spring Boot 4.1.0, Java 21, Maven, package base `com.eshghi.spring_boot_rest`
- **Data:** 2026-07-17
- **Vincolo:** progetto personale → solo librerie open-source da Maven Central (jjwt è pubblico → OK).

> **STATO (2026-07-17): ✅ BACKEND COMPLETO E TESTATO.** Fasi 1–7 fatte, compilate e verificate
> end-to-end via curl + Postman. Resta l'**integrazione frontend** (React `JOBPORTAL-1`).

---

## Concetto (HTTP Basic → JWT)

```
1. POST /login {username,password}   -- una volta sola
2. il server valida le credenziali (AppUserService.authenticate + BCrypt)
3. crea un TOKEN firmato:  header.payload.firma  (payload = sub, roles, exp)
4. risponde { "token": "eyJ..." }
5. il client manda su OGNI richiesta:  Authorization: Bearer eyJ...
6. un FILTRO valida il token e popola il SecurityContext  ->  /whoami e endpoint protetti OK
```

Scelte: libreria **jjwt** (io.jsonwebtoken 0.12.x); firma **HS/HMAC** con segreto in `application.yaml`.

---

## Fase 1 — Dipendenza jjwt (`pom.xml`)  ✅
`jjwt-api` (compile) + `jjwt-impl` + `jjwt-jackson` (runtime), versione **0.12.6** da Maven Central.

## Fase 2 — Config segreto (`application.yaml`)  ✅
Blocco a **livello radice**:
```yaml
jwt:
  secret: "<stringa >= 32 caratteri>"   # HS256 richiede chiave >= 256 bit
  expiration-ms: 3600000                # 1 ora
```
> ⚠️ Errore evitato: se annidato sotto `spring:` diventa `spring.jwt.*` e `${jwt.secret}` non lo trova.
> Nota: segreto lungo (≥48 byte) → jjwt seleziona **HS384**.

## Fase 3 — `security/JwtService.java`  ✅
- `SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(UTF_8))` (costruttore).
- `generateToken(username, roles)`: `Jwts.builder().subject(...).claim("roles", roles).issuedAt(...)
  .expiration(...).signWith(key).compact()`.
- `parseClaims`: `Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload()`.
- `isTokenValid`: try/catch su `JwtException | IllegalArgumentException`.
- `extractUsername` / `extractRoles` via `parseClaims`.

## Fase 4 — Autenticazione manuale (`service/AppUserService.java`)  ✅
`authenticate(username, password)`: `loadUserByUsername` → `passwordEncoder.matches(raw, encoded)`
(mai `equals`: BCrypt ha il salt) → `UsernamePasswordAuthenticationToken(userDetails, null,
authorities)` se ok, altrimenti `BadCredentialsException`.
> Scelta: approccio manuale → **niente bean `AuthenticationManager`** (mostra cosa fa il manager sotto).

## Fase 5 — `/login` (`controller/AuthController.java` + `LoginRequest`)  ✅
- `record LoginRequest(String username, String password)`.
- `login(@RequestBody LoginRequest)`: `authenticate(...)` → estrae `getName()` + authorities →
  `jwtService.generateToken(...)` → ritorna `Map.of("token", token)`.
- **`/whoami` NON toccato** (obiettivo iniziale): ora l'`Authentication` arriva dal filtro JWT.

## Fase 6 — `security/JwtAuthenticationFilter.java`  ✅
`extends OncePerRequestFilter`. Header `Authorization` → `substring(7)` (toglie `"Bearer "`) →
`isTokenValid` → `SimpleGrantedAuthority` **così come sono** (ruoli già `ROLE_*` → niente `.roles()`) →
`SecurityContextHolder...setAuthentication`. Import `jakarta.servlet.*`. `filterChain.doFilter` sempre.

## Fase 7 — Cablaggio (`config/SecurityConfig.java`)  ✅
- Parametro `JwtAuthenticationFilter jwtFilter` nel bean `filterChain`.
- `.sessionManagement(sm -> sm.sessionCreationPolicy(STATELESS))`.
- `.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)`.
- `POST /login` aggiunto a `permitAll`. `httpBasic` lasciato attivo (transizione).

## Fase 8 — Test  ✅
Curl end-to-end (6 controlli verdi) + Postman `docs/jwt-auth.postman_collection.json`
(login salva `{{token}}` per le richieste protette).

---

## Fase 9 — Frontend `JOBPORTAL-1` (React)  ⏳ DA FARE

Non ancora iniziata. Passi previsti:
1. **Login UI**: form che chiama `POST /login`; al 200 salva `token` (es. `localStorage`).
2. **Invio automatico**: interceptor axios (o wrapper fetch) che aggiunge
   `Authorization: Bearer <token>` a ogni richiesta.
3. **Gestione 401**: se una chiamata torna 401 (token scaduto/assente) → pulisci il token e
   redirect al login.
4. **UI per ruolo**: mostra/nascondi pulsanti (es. DELETE solo ADMIN) leggendo i `roles` da `/whoami`.
5. **CORS**: già gestito da `CorsConfig` + `.cors()` in SecurityConfig; verificare che l'header
   `Authorization` sia consentito.

---

## Mappa file (backend)
```
spring-boot-rest/
├── pom.xml                                        (Fase 1: +3 dip. jjwt 0.12.6)
├── src/main/resources/application.yaml            (Fase 2: jwt.secret / jwt.expiration-ms)
├── docs/jwt-auth.postman_collection.json          (Fase 8)
└── src/main/java/com/eshghi/spring_boot_rest/
    ├── security/JwtService.java                   (Fase 3)  ⭐ create/valida token
    ├── security/JwtAuthenticationFilter.java      (Fase 6)  ⭐ filtro per-request
    ├── service/AppUserService.java                (Fase 4)  +authenticate(...)
    ├── controller/LoginRequest.java               (Fase 5)  DTO
    ├── controller/AuthController.java             (Fase 5)  /login riscritto
    └── config/SecurityConfig.java                 (Fase 7)  stateless + filtro + /login pubblico
```

## Note aperte / hardening
- **Segreto** `jwt.secret` in chiaro nel file versionato → spostare in `application-local.yaml`
  (non versionato) o env var (OWASP #2/#5).
- `SecurityConfig`: rimuovere import inutilizzati (`User`, `UserDetails`, `InMemoryUserDetailsManager`).
- Opzionale: rimuovere `httpBasic` (JWT-only); refresh token; scadenza più corta + rinnovo.
