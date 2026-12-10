# DevConnect

A Spring Boot REST API for developers and the projects they own or join. Built as a class lab.

## Run locally (Windows)

1. Start PostgreSQL and create the database `devconnectB` with the user named in `src/main/resources/application.properties`.
2. From the project folder:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. Seed skills, since no endpoint creates them:

   ```sql
   INSERT INTO skills (name, category) VALUES ('Java', 'Language'), ('Spring', 'Framework'), ('React', 'Frontend');
   ```

4. Check `http://localhost:8080/health`.

Run the tests (they use an in-memory H2 database, not PostgreSQL):

```powershell
.\mvnw.cmd test
```

## Tech stack

| Part | Choice | Why |
|---|---|---|
| Framework | Spring Boot 4, Java 17 | Course stack |
| Persistence | Spring Data JPA (Hibernate) | Repositories without hand-written SQL |
| Database | PostgreSQL | Data survives restarts (`ddl-auto=update`) |
| Tests | JUnit 5, MockMvc, H2 | Full HTTP checks without a real database |

## Architecture

```
Controller  ->  Service  ->  Repository  ->  PostgreSQL
 (HTTP, DTOs)   (rules,       (Spring Data
                 404/409,      JPA)
                 mapping)
```

Controllers accept and return DTOs only. Services resolve related records through repositories and map entities to response DTOs inside a transaction.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/api/v1/developers` | 201 | 400, 404 unknown skillId, 409 email or phone used |
| GET | `/api/v1/developers` | 200 | |
| GET | `/api/v1/developers/{id}` | 200 | 404 |
| PUT | `/api/v1/developers/{id}` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | 200 | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=Java` | 200 | |
| GET | `/api/v1/developers/{id}/projects` | 200 (owned and member projects) | 404 |
| POST | `/api/v1/projects` | 201 | 400, 404 unknown ownerId, 409 same title for owner |
| GET | `/api/v1/projects` | 200 | |
| GET | `/api/v1/projects/{id}` | 200 | 404 |
| PUT | `/api/v1/projects/{id}` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | 200 | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill=Java` | 200 (owner or a member has the skill) | |

PATCH leaves any missing or null field unchanged, so it cannot clear a field; use PUT for that.

## Known limits

- No endpoints for skills or project members; add them with SQL.
- Duplicate LinkedIn or GitHub URLs and text over 255 characters return 500 instead of 409 or 400.
