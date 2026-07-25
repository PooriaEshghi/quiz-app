# Roadmap — Test SOAP in locale (progetto di pratica)

Obiettivo: implementare nel progetto `spring-boot-rest` un **esempio SOAP funzionante e testabile in locale**,
riproducendo i meccanismi del client reale `RegistroImpreseWebServiceClient` (repo Roma Capitale,
`spor_roma-capitale-get-pratica`), che oggi è congelato/commentato.

- **Progetto target:** `C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest`
- **Stack:** Spring Boot 4.1.0, Java 21, Maven, package base `com.eshghi.spring_boot_rest`
- **Data:** 2026-07-13
- **Regola:** tutto in locale su questa macchina (nessuna chiamata a servizi esterni; il "server" è finto e gira in-app).

> **STATO (2026-07-14): ✅ IMPLEMENTATO E TESTATO IN LOCALE.**
> Tutte le fasi 1–6 completate. In più rispetto al piano iniziale:
> - seconda operazione SOAP **`notificaPratica`** ("invio pratica alla Camera di Commercio") — vedi **Fase 7**;
> - endpoint di **download ricevuta in PDF** (`/soap-test/ricevuta`);
> - **Postman collection** pronta (`docs/soap-demo.postman_collection.json`).
>
> Scostamenti rispetto al piano (deliberati): vedi sezione **"Scostamenti dal piano"** in fondo.

---

## 0. Cosa vogliamo dimostrare (dal codice reale)

I meccanismi SOAP da riprodurre, con riferimento a `RegistroImpreseWebServiceClient.java`:

| Meccanismo | Nel codice reale | Cosa riprodurre nell'esempio |
|-----------|------------------|------------------------------|
| Costruzione manuale del messaggio SOAP 1.1 (SAAJ) | righe 853-854 (`MessageFactory` / `createMessage`) | Client che crea un `SOAPMessage` a mano |
| Marshalling JAXB dentro il `<soap:Body>` | riga 856-862 (`marshaller.marshal(root, msg.getSOAPBody())`) | Oggetto richiesta JAXB serializzato nel body |
| Allegato binario referenziato via CID (MTOM/XOP) | righe 864-892 (`createAttachmentPart` / `setContentId` / `addAttachmentPart`) | `AttachmentPart` con Content-ID |
| Invio sincrono e lettura risposta | righe 894-896 (`Dispatch.invoke` + unmarshal) | Invio via `SOAPConnection.call` (equivalente SAAJ) |
| Gestione errore via codice numerico nel body | righe 904-925 (`esitoRichiesta != 0`) | Lettura di `esitoRichiesta` dalla risposta |
| Estrazione allegato dalla risposta via CID | righe 1236-1283 (`creaFileGenericoFromAllegatoRI` + `findAttachmentByCid`) | `substring(CONTENT_ID_PREFIX.length())` + ricerca per CID |
| Interruttore integrazione per ambiente | riga 69 (`ws.registroimprese.attivo`) | flag di config `soap.demo.enabled` |

> Nota MTOM vs SwA: il codice reale abilita **MTOM/XOP** (`setMTOMEnabled`, riga 150). Con il solo SAAJ
> `SOAPConnection` gli allegati viaggiano come **SwA** (SOAP with Attachments, `multipart/related`). Il
> **meccanismo CID è identico** (binario in una parte MIME separata referenziata da `cid:`); useremo SwA
> per semplicità e citeremo dove il reale differisce.

---

## Prerequisiti — GIÀ soddisfatti (verificato in `~/.m2`)

Le dipendenze SOAP sono già in cache locale, quindi la build non deve scaricare nulla di nuovo:

- `jakarta.xml.soap:jakarta.xml.soap-api` → **3.0.2**
- `com.sun.xml.messaging.saaj:saaj-impl` → **3.0.4**  (implementazione SAAJ)
- `jakarta.xml.bind:jakarta.xml.bind-api` → **4.0.x**
- `org.glassfish.jaxb:jaxb-runtime` → **4.0.x**

Ambiente app: porta default **8080**, nessun `context-path` → endpoint locale del finto server:
`http://localhost:8080/ws/ProtocolloSUAPWS`.

---

## Fase 1 — Dipendenze (`pom.xml`)

Aggiungere (le versioni di JAXB sono gestite dal BOM di Spring Boot; SAAJ va esplicitato):

```xml
<!-- SOAP: SAAJ (API + impl) per costruire/leggere SOAPMessage a mano -->
<dependency>
    <groupId>jakarta.xml.soap</groupId>
    <artifactId>jakarta.xml.soap-api</artifactId>
    <version>3.0.2</version>
</dependency>
<dependency>
    <groupId>com.sun.xml.messaging.saaj</groupId>
    <artifactId>saaj-impl</artifactId>
    <version>3.0.4</version>
</dependency>

<!-- JAXB: marshalling oggetti <-> XML del body SOAP -->
<dependency>
    <groupId>jakarta.xml.bind</groupId>
    <artifactId>jakarta.xml.bind-api</artifactId>
</dependency>
<dependency>
    <groupId>org.glassfish.jaxb</groupId>
    <artifactId>jaxb-runtime</artifactId>
    <scope>runtime</scope>
</dependency>
```

- [x] Aggiunte le 4 dipendenze
- [x] `mvn -o dependency:resolve` OK (offline, tutto da cache)

---

## Fase 2 — Modello JAXB (nuovo package `com.eshghi.spring_boot_rest.soap.model`)

Due POJO con annotazioni JAXB, namespace di fantasia coerente con l'esempio reale:

- `RichiestaIscrizione` — `@XmlRootElement(namespace="http://demo.infocamere.local/")`, campo `codiceFiscale`.
- `RispostaIscrizione` — campi: `esitoRichiesta` (int, 0 = ok), `denominazione`, `numeroRea`,
  `annoProtocollo`, `numeroProtocollo`.

Passi:
- [x] Creato `RichiestaIscrizione` con `@XmlRootElement` + `@XmlAccessorType(XmlAccessType.FIELD)`
- [x] Creato `RispostaIscrizione`
- [ ] (Opzionale) `ObjectFactory` — **non necessario**: il dispatch per elemento radice avviene via `@XmlRootElement`

---

## Fase 3 — Client SOAP (`com.eshghi.spring_boot_rest.soap.RegistroImpreseSoapClient`)

Classe `@Service` che **rispecchia** `RegistroImpreseWebServiceClient`. Metodo principale
`richiestaIscrizione(String codiceFiscale)`:

1. `MessageFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL)` → `createMessage()`  *(cfr. reale 853)*
2. `JAXBContext` + `Marshaller` → marshal della `RichiestaIscrizione` in `msg.getSOAPBody()`  *(cfr. reale 862)*
3. Costante `CONTENT_ID_PREFIX = "cid:"` *(cfr. reale 32)*; aggiungere un `AttachmentPart` "documento pratica"
   con `setContentId(...)` e `addAttachmentPart(...)`  *(cfr. reale 867-871)*
4. `SOAPConnectionFactory` → `SOAPConnection.call(msg, endpointUrl)`  *(equivalente di `Dispatch.invoke`, reale 894)*
5. Lettura risposta: unmarshal del body → `RispostaIscrizione`; se `esitoRichiesta != 0` → ritorna errore
   *(cfr. reale 904-925)*
6. Estrazione allegato "visura" dalla risposta **per CID** — la riga chiave:
   ```java
   String cid = href.substring(CONTENT_ID_PREFIX.length()); // toglie "cid:"  (cfr. reale 1244)
   AttachmentPart att = findAttachmentByCid(response, cid);  // (cfr. reale 1270)
   byte[] visura = att.getRawContentBytes();
   ```
7. Ritorna un piccolo DTO risultato (`SoapTestResult`) con: xml richiesta, xml risposta, esito,
   protocollo, dimensione visura.

Passi:
- [x] `RegistroImpreseSoapClient` con `richiestaIscrizione(...)`
- [x] helper `findAttachmentByCid(SOAPMessage, String)` (spostato in `SoapSupport`, condiviso client/server; usa `contains` sul Content-Id)
- [x] flag `@Value("${soap.demo.enabled:true}")` per riprodurre l'interruttore d'ambiente
- [x] endpoint URL da config `@Value("${soap.demo.endpoint:http://localhost:8080/ws/ProtocolloSUAPWS}")`

---

## Fase 4 — Finto server SOAP (`com.eshghi.spring_boot_rest.soap.RegistroImpreseFakeEndpoint`)

Un `@RestController` che simula InfoCamere, tutto in locale:

- `@PostMapping(value="/ws/ProtocolloSUAPWS", consumes=..., produces=...)`
- Riceve i byte grezzi (`@RequestBody byte[]`) + gli header HTTP; ricostruisce `MimeHeaders` e fa
  `MessageFactory.createMessage(headers, inputStream)` (gestisce sia text/xml sia multipart/related).
- Legge `codiceFiscale` dal body.
- Costruisce la **risposta SOAP**: `RispostaIscrizione` con `esitoRichiesta=0`, dati impresa finti, protocollo
  finto; allega una finta **"visura"** (`AttachmentPart`, alcuni byte, es. un PDF/testo) con un Content-ID.
- Scrive la risposta con `msg.writeTo(...)` impostando gli header dal `msg.getMimeHeaders()`.

Passi:
- [x] Controller `/ws/ProtocolloSUAPWS` che parsa il `SOAPMessage` in ingresso
- [x] Genera risposta con protocollo + allegato visura con CID
- [x] Caso di errore simulabile (es. `cf` = `"ERRORE"` → `esitoRichiesta=99`)

---

## Fase 5 — Endpoint di trigger per il test (`SoapTestController`)

Un `@RestController` comodo da chiamare dal browser/curl:

- `GET /soap-test?cf=RSSMRA80A01H501U` → invoca `RegistroImpreseSoapClient.richiestaIscrizione(cf)` e
  restituisce un JSON con: XML richiesta, XML risposta, esito, protocollo, byte visura.

Passi:
- [x] `SoapTestController` con `GET /soap-test`
- [x] Ritorna `SoapTestResult` (serializzato JSON)

---

## Fase 6 — Avvio e test in locale

```powershell
cd C:\Practice-Project\Spring-boot-React-Practis\spring-boot-rest
mvn spring-boot:run
```

> Nota: l'app avvia anche JPA/Postgres (vedi `application.yaml`: `localhost:5433/hibproject`).
> Se Postgres non è attivo e blocca l'avvio, valutare un profilo che escluda l'autoconfig DataSource
> **solo per il test SOAP** (es. `spring.autoconfigure.exclude` di `DataSourceAutoConfiguration`), oppure
> avviare Postgres. Da decidere in fase implementativa.

Test:
```powershell
# caso valido
curl "http://localhost:8080/soap-test?cf=RSSMRA80A01H501U"
# caso errore simulato
curl "http://localhost:8080/soap-test?cf=ERRORE"
```

### Checklist test
- [x] Chiamata valida → `esitoRichiesta=0`, protocollo valorizzato, `visuraBytes > 0` (91 byte)
- [x] Nei log dell'app compare l'XML SOAP di richiesta e risposta (leggibile)
- [x] L'allegato visura viene ritrovato **per CID** (dimostra `substring("cid:")`)
- [x] Caso errore → `esitoRichiesta != 0` (99) gestito senza eccezioni
- [x] `soap.demo.enabled=false` → il client ritorna "NON INTEGRATO" senza chiamare (come il reale)

> **Nota avvio:** l'app richiede Postgres su `localhost:5433` (già attivo nei test). Inoltre si è
> reso necessario correggere un bug **pre-esistente e non-SOAP** in `StudentRepo` (`FindByname`
> con `@Query` vuoto non era una query derivabile e bloccava l'avvio del contesto). Fix applicato:
> `@Query("SELECT s FROM Student s WHERE s.name = ?1") Student FindByName(String)` + allineamento
> della chiamata in `StudentService`.

---

## Fase 7 — Seconda operazione: `notificaPratica` (invio pratica alla Camera di Commercio)

**Stato:** ✅ implementata e testata. Mirror di `notificaRicezionePratica` / `inviaComunicazioneREA`.

Un solo endpoint SOAP `/ws/ProtocolloSUAPWS` che **smista per nome dell'elemento radice** del body
(`richiestaIscrizione` | `notificaPratica`), come un vero servizio SOAP multi-operazione.

### Modello JAXB
- `NotificaPraticaRequest` (`@XmlRootElement name="notificaPratica"`): `codiceFiscale`, `denominazione`,
  `tipoPratica`, `nomeFileDocumento`, `documento` (`byte[]` → `xsd:base64Binary`).
- `NotificaPraticaResponse`: `esitoNotifica` (0=ok), `dettaglioEsito`, `annoProtocollo`,
  `numeroProtocollo`, `ricevutaHref` (`cid:<id>`).

### Flusso
1. Il client invia il documento come **base64 nel body** (un solo XML → Postman-friendly).
2. Il finto server "protocolla" e restituisce `numeroProtocollo` + una **ricevuta PDF** come allegato
   SwA, referenziata via `Content-Id` (stesso meccanismo CID della visura).
3. Il client estrae la ricevuta **per CID** (`href.substring("cid:".length())` + `findAttachmentByCid`).

### Trigger REST
- `GET /soap-test/notifica?cf=RSSMRA80A01H501U&tipo=SCIA%20apertura%20cinema` → JSON con
  `documentoInviatoBytes`, `numeroProtocollo`, ricevuta (`visuraBytes`/`visuraPreview`).

### Checklist test Fase 7
- [x] Invio valido → `esitoNotifica=0`, protocollo `RI-0009999-...`, ricevuta ritrovata per CID
- [x] `cf=ERRORE` → `esitoNotifica=99`; `documento` vuoto → `esitoNotifica=88`
- [x] Dispatch per elemento radice (iscrizione vs notifica) sullo stesso endpoint

---

## Fase 8 — Download ricevuta in binario

**Stato:** ✅ implementata e testata.

- `GET /soap-test/ricevuta?cf=RSSMRA80A01H501U` → invia la pratica e restituisce la **ricevuta come
  file PDF** (`application/pdf`, `Content-Disposition: attachment`), estratta per CID dalla risposta
  SOAP multipart.
- Caso errore/servizio disattivo → `422` con messaggio testuale.
- Implementazione: campo `visuraContent` (`byte[]`, `@JsonIgnore`) in `SoapTestResult`, popolato dal
  client sia per la visura sia per la ricevuta; il controller lo serve come binario.

---

## Fase 9 — Postman collection

**Stato:** ✅ pronta: `docs/soap-demo.postman_collection.json` (variabile `{{baseUrl}}=http://localhost:8080`).

Contiene 7 richieste in 3 gruppi:
- **SOAP diretto** (POST `/ws/ProtocolloSUAPWS`, `text/xml`): `richiestaIscrizione` valido/errore,
  `notificaPratica` valido/errore;
- **Trigger REST (JSON)**: `/soap-test`, `/soap-test/notifica`;
- **Download ricevuta (PDF)**: `/soap-test/ricevuta`.

Import: *Import → File →* seleziona il `.json`. Per salvare il PDF: *Send → Save Response → Save to a file*.
Da SOAP diretto, la risposta valida è `multipart/related`: Postman mostra il corpo grezzo con i
boundary (utile per vedere il legame `cid:` ↔ `Content-ID`); non estrae l'allegato automaticamente.

---

## Scostamenti dal piano (deliberati)

1. **Richiesta senza allegato MTOM/SwA.** Il parsing SwA della *richiesta* dallo servlet stream con
   SAAJ falliva (`Missing Start Boundary`). Quindi: richieste come SOAP `text/xml` semplice; per
   `notificaPratica` il documento viaggia come **base64 nel body**. Il meccanismo CID resta
   dimostrato pienamente sulla **risposta** (visura/ricevuta come allegato SwA). Nel client reale la
   richiesta usa MTOM/XOP via `Dispatch` + `MTOMFeature`.
2. **File extra `SoapSupport.java`** (non nella mappa iniziale): helper condivisi client/server
   (JAXBContext statico, marshal/unmarshal body, XML leggibile, `findAttachmentByCid`), per evitare
   duplicazione.
3. **Fix a un file esistente oltre al `pom.xml`**: `StudentRepo`/`StudentService` (bug pre-esistente
   non-SOAP che bloccava l'avvio — vedi nota in Fase 6).

---

## Mappa file da creare (riepilogo)

```
spring-boot-rest/
├── pom.xml                                   (Fase 1: +4 dipendenze)
├── docs/soap-demo.postman_collection.json    (Fase 9)  Postman collection
└── src/main/java/com/eshghi/spring_boot_rest/soap/
    ├── model/RichiestaIscrizione.java        (Fase 2)
    ├── model/RispostaIscrizione.java         (Fase 2)
    ├── model/NotificaPraticaRequest.java     (Fase 7)  invio pratica
    ├── model/NotificaPraticaResponse.java    (Fase 7)
    ├── SoapSupport.java                       (extra)   helper SAAJ/JAXB condivisi
    ├── RegistroImpreseSoapClient.java        (Fase 3+7)  ⭐ mirror del codice reale
    ├── RegistroImpreseFakeEndpoint.java      (Fase 4+7)  finto InfoCamere (dispatch per operazione)
    ├── SoapTestController.java               (Fase 5+7+8) trigger /soap-test, /notifica, /ricevuta
    └── dto/SoapTestResult.java               (Fase 3/5/8)
```

File esistenti modificati: `pom.xml` (aggiunte); `repo/StudentRepo.java` + `service/StudentService.java`
(fix bug pre-esistente di avvio, non-SOAP — vedi Fase 6).

---

## Rischi / punti aperti — esito (post-implementazione)

1. **Postgres all'avvio**: ✅ risolto avviando Postgres su `localhost:5433` (già attivo nei test). L'esclusione
   dell'autoconfig DataSource resta un'opzione documentata ma non è stata necessaria.
2. **MTOM vs SwA**: ✅ scelto **SwA** (SAAJ puro) come da piano. Il meccanismo CID è dimostrato pienamente
   sulla risposta. MTOM/XOP "vero" (JAX-WS RT `Dispatch` + `MTOMFeature`) resta fuori scope — vedi "Scostamenti".
3. **Namespace/JAXB**: ✅ coerenza mantenuta tra `@XmlRootElement(namespace=...)` e `QName` nel client; il
   dispatch multi-operazione avviene per nome dell'elemento radice (nessun `ObjectFactory` necessario).
4. **Self-call HTTP**: ✅ nessun blocco: client e finto server sulla stessa app 8080, l'endpoint `/ws/...`
   non è filtrato da security/CORS (`CorsConfig`).

---

## Sequenza consigliata

```
Fase 1 (pom)  →  Fase 2 (model)  →  Fase 4 (finto server)  →  Fase 3 (client)  →  Fase 5 (trigger)  →  Fase 6 (test)
   →  Fase 7 (notificaPratica)  →  Fase 8 (download ricevuta)  →  Fase 9 (Postman collection)
```

> Motivo dell'ordine: avere prima il finto server permette di testare il client man mano.
> Le fasi 7–9 sono estensioni aggiunte dopo il completamento del flusso base (fasi 1–6).
