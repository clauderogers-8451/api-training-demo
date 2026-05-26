# API Training Demo

A hands-on Spring Boot exercise for the 84.51° API learning pathway.
Clone the repo, follow the notebook, and build a working Book API in ~75 minutes.

## Training files

| File | Description |
|------|-------------|
| [Intro & Setup](training/INTRO_INSTRUCTIONS.md) | Start here — prerequisites, setup, and facilitation guide |
| [Exercise Notebook](training/EXERCISE_NOTEBOOK.md) | The exercise — work through this top to bottom |
| [Solution Notebook](training/SOLUTION_NOTEBOOK.md) | Filled answers with explanations |
| [Postman Collection](training/book-api.postman_collection.json) | Import into Postman to test your endpoints |
| [Postman Environment](training/book-api.postman_environment.json) | Import alongside the collection |

## Quick start

```bash
git clone https://github.com/clauderogers-8451/api-training-demo
cd api-training-demo
mvn spring-boot:run
```

Then open `training/INTRO_INSTRUCTIONS.md` and follow the setup instructions.

## What you will build

A small in-memory Book API with six endpoints:

| Method | Path | Status Codes |
|--------|------|--------------|
| GET | `/api/v1/books` | 200 |
| GET | `/api/v1/books/{id}` | 200, 404 |
| GET | `/api/v1/books?genre=...` | 200 |
| POST | `/api/v1/books` | 201, 400, 401 |
| PUT | `/api/v1/books/{id}` | 200, 401, 404 |
| DELETE | `/api/v1/books/{id}` | 204, 401 |

## Prerequisites

- Java 21
- Maven (`mvn -version` to verify)
- An IDE (IntelliJ IDEA recommended)
- Postman (optional — curl commands are also provided throughout the notebook)
