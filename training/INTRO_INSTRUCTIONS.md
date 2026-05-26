# Spring Boot API Training Demo — Intro Instructions

## What you will build

A small in-memory Book API with six endpoints that cover the full range
of HTTP methods, status codes, and API behaviors introduced in the
D1–D5 learning pathway. The project is ~80% complete. Your job is to
finalize the controller logic, wire up an authentication guard, add
request validation, instrument local logging, and write two tests.

**Endpoints you will finish:**

| Method | Path | Status Codes |
|--------|------|--------------|
| GET | `/api/v1/books` | 200 |
| GET | `/api/v1/books/{id}` | 200, 404 |
| GET | `/api/v1/books?genre=...` | 200 |
| POST | `/api/v1/books` | 201, 400, 401 |
| PUT | `/api/v1/books/{id}` | 200, 401, 404 |
| DELETE | `/api/v1/books/{id}` | 204, 401 |

---

## Testing your endpoints

Two options — pick whichever you prefer:

**Postman (recommended):** Import both files from the `training/` folder:
1. `book-api.postman_collection.json` — all requests organized by section
2. `book-api.postman_environment.json` — sets `baseUrl` and `apiKey` variables

In Postman: `File → Import` → select both files → select the
`Book API — Local` environment from the top-right dropdown before
sending any requests.

**curl:** Commands are provided inline throughout the notebook for every
verification step. Section 1 walks through the anatomy of a curl command
before you use one.

---

## Prerequisites

- Java 21 installed and configured for this project
- Maven available — verify with `mvn -version`
- An IDE (IntelliJ IDEA recommended)

---

## Setup

```bash
# Verify Maven picks up the project
mvn -q compile

# Start the application
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. Leave it running in one
terminal and work in your IDE in another.

---

## Notebook cell types

| Tag | What it means |
|-----|---------------|
| `SETUP` | Run this as-is — initializes the app or verifies state |
| `TODO X.Y` | You must fill in code here before moving on |
| `CURL` | Run this command to verify your work after a TODO |
| `REFLECT` | No code — a short question to think through or discuss |

TODOs are numbered by section. `TODO 4.2` = Section 4, second task.

---

## Suggested facilitation flow (~75 minutes)

| Time | Section |
|------|---------|
| 0:00 – 0:08 | Section 0 — Setup and orientation |
| 0:08 – 0:15 | Section 1 — curl orientation |
| 0:15 – 0:27 | Section 2 — GET endpoints |
| 0:27 – 0:35 | Section 3 — Filtered GET |
| 0:35 – 0:50 | Section 4 — POST, PUT, DELETE |
| 0:50 – 1:00 | Section 5 — Authentication guard |
| 1:00 – 1:07 | Section 6 — Request validation |
| 1:07 – 1:17 | Section 7 — Local logging |
| 1:17 – 1:27 | Section 8 — Write tests |
| 1:27 – 1:30 | Wrap-up |

**60-minute version:** Skip Section 3 and Section 7. Cover the core
HTTP method and auth concepts in Sections 2, 4, 5, 6, and 8.

**90-minute stretch:** After completing all sections, attempt the
optional stretch tasks at the end of the exercise notebook.

---

## Optional stretch tasks

- Add a `GET /api/v1/books?author=...` filter (mirrors Section 3)
- Add a `PATCH /api/v1/books/{id}` endpoint for partial updates — how
  does it differ from PUT in terms of idempotency?
- Add an `@ExceptionHandler` for validation errors that returns a
  structured JSON error body instead of Spring's default
- Write a third test: `POST /api/v1/books` with a valid key and valid
  body — assert `201` and that the response body contains the title sent
