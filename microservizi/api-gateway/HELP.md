# api-gateway

Spring Cloud Gateway (WebFlux) + Eureka. **Porta unica per il client: `8765`.**

## Architettura

```text
Client (Postman / React)
        │
        ▼
  api-gateway :8765
        │  lb:// via Eureka
   ┌────┴────┐
   ▼         ▼
question   quiz
 :8082     :8083
```

## Avvio (ordine)

1. `service-registry` → http://localhost:8761  
2. `question-service` → :8082 (opz. 2ª istanza :8084)  
3. `quiz-service` → :8083  
4. `api-gateway` → :8765  

```powershell
cd microservizi/api-gateway
.\mvnw.cmd spring-boot:run
```

## Route

| Path gateway | Target Eureka | Esempio |
|---|---|---|
| `/quiz/**` | `QUIZ-SERVICE` | `POST http://localhost:8765/quiz/create` |
| `/question/**` | `QUESTION-SERVICE` | `POST http://localhost:8765/question/getQuestions` |
| `/quiz-service/**` | discovery locator | path automatico |
| `/question-service/**` | discovery locator | path automatico |

## Esempi Postman (via gateway)

### Create quiz

```http
POST http://localhost:8765/quiz/create
Content-Type: application/json

{
  "categoryName": "Java",
  "numQuestions": 2,
  "title": "Via Gateway"
}
```

### Domande da id

```http
POST http://localhost:8765/question/getQuestions
Content-Type: application/json

[1, 2]
```

### Health

```http
GET http://localhost:8765/actuator/health
```

## Frontend

Punta il client quiz a:

```env
REACT_APP_QUIZ_API_URL=http://localhost:8765
```

Non serve più chiamare :8082 / :8083 dal browser.
