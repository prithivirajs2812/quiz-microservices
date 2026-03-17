# Quiz App – Microservices

Monolith split into **4 independent Spring Boot services**.  
The original `quiz-backend` folder is **unchanged**.

---

## Architecture

```
Frontend (5173)
      │
      ▼
API Gateway   :8080  ──── routes all /api/** traffic
      │
      ├── /api/auth/**      → User Service     :8081  (quiz_user_db)
      ├── /api/questions/** → Question Service :8082  (quiz_question_db)
      ├── /api/quiz/**      → Question Service :8082
      ├── /api/result/**    → Question Service :8082
      └── /api/scores/**    → Score Service    :8083  (quiz_score_db)
```

When a question is added / updated / deleted, `question-service` calls
`DELETE http://score-service:8083/api/scores/clear` automatically (same behaviour as monolith).

---

## Option A — Run Locally (4 terminals, MySQL must be running)

> Make sure MySQL is running on port 3306 with user `root` / password `root`.

```powershell
# Terminal 1
cd quiz-microservices\user-service
mvnw.cmd spring-boot:run

# Terminal 2
cd quiz-microservices\question-service
mvnw.cmd spring-boot:run

# Terminal 3
cd quiz-microservices\score-service
mvnw.cmd spring-boot:run

# Terminal 4
cd quiz-microservices\api-gateway
mvnw.cmd spring-boot:run
```

> **Note:** `mvnw` wrapper files are not included (not copied from monolith).  
> Use `mvn spring-boot:run` if Maven is installed, or import into IntelliJ and run each service from there.

---

## Option B — Docker Compose (Docker must be installed)

```powershell
cd quiz-microservices
docker compose up --build
```

All services + MySQL start automatically with one command.

---

## API Endpoints (all via Gateway on port 8080)

| Method | URL | Service | Description |
|--------|-----|---------|-------------|
| POST | `/api/auth/register` | User | Register user |
| POST | `/api/auth/login` | User | Login |
| POST | `/api/questions/add` | Question | Add question (clears scores) |
| GET  | `/api/questions/all` | Question | List all questions |
| PUT  | `/api/questions/update/{id}` | Question | Update question (clears scores) |
| DELETE | `/api/questions/delete/{id}` | Question | Delete question (clears scores) |
| POST | `/api/quiz/submit` | Question | Quick quiz submit (no save) |
| POST | `/api/result/submit` | Question | Submit with list of answers |
| POST | `/api/scores/submit` | Score | Save score to DB |
| GET  | `/api/scores/leaderboard` | Score | Leaderboard |
| GET  | `/api/scores/history?email=` | Score | User's score history |
| DELETE | `/api/scores/clear` | Score | *(Internal)* Clear all scores |

---

## Database Schemas

Each service creates its own schema automatically on first run (JPA ddl-auto=update):

| Service | DB Schema |
|---------|-----------|
| user-service | `quiz_user_db` |
| question-service | `quiz_question_db` |
| score-service | `quiz_score_db` |
