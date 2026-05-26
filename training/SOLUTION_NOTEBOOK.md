# Spring Boot API Training — Solution Notebook

This is structurally identical to the exercise notebook. Every TODO is
filled with the correct answer followed by a one-line explanation of why
that choice is correct.

---

## Section 0 — Setup and Orientation

### SETUP — Compile and start the application

```bash
mvn spring-boot:run
```

---

### SETUP — Read the existing code

Open these files in your IDE and read through them before writing
anything:

- `src/main/java/com/apiTraining/demo/model/Book.java`
- `src/main/java/com/apiTraining/demo/repository/BookRepository.java`
- `src/main/java/com/apiTraining/demo/controller/BookController.java`
- `src/main/java/com/apiTraining/demo/filter/ApiKeyFilter.java`

---

### REFLECT 0.1

The controller methods exist but none have HTTP mapping annotations yet.
What do you think happens if you try to call one of those endpoints
right now — before adding any annotations?

**Answer:** Spring has no idea those methods should handle HTTP requests.
Calling any path on this server returns `404` because no routes are
registered yet.

---

## Section 1 — curl Orientation

### The anatomy of a curl command

```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "X-API-Key: training-secret-key" \
  -d '{"title":"Dune","author":"Frank Herbert","genre":"sci-fi"}'
```

| Part | What it does |
|------|--------------|
| `-X POST` | Sets the HTTP method |
| `http://localhost:8080/api/v1/books` | scheme + host + path |
| `-H "Content-Type: application/json"` | Adds a request header |
| `-d '{...}'` | Sets the request body |

---

### TODO 1.1 — Complete this curl command

```bash
curl -X GET http://localhost:8080/api/v1/books
```

**Why:** `-X GET` sets the HTTP method. `GET` is also the default when
`-X` is omitted, but being explicit reinforces the habit.

---

### TODO 1.2 — Add the Content-Type header

```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Test Book","author":"Test Author","genre":"fiction"}'
```

**Why:** `Content-Type: application/json` tells the server how to parse
the request body. Without it, Spring may reject the body or misread it.

---

### REFLECT 1.1

What is the difference between a path parameter and a query parameter?

**Answer:** A path parameter is embedded in the URL path and identifies
a specific resource: `/api/v1/books/42`. A query parameter is appended
after `?` and typically filters or modifies the response:
`/api/v1/books?genre=sci-fi`. Example using both:
`/api/v1/books/42?format=summary`

---

## Section 2 — GET Endpoints

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

---

### TODO 2.1 — Map the GET all books endpoint

```java
@GetMapping
public List<Book> getAllBooks() {
    return repository.findAll();
}
```

**Why:** `@GetMapping` registers this method as the handler for
`GET /api/v1/books`. No path argument is needed because the class-level
`@RequestMapping("/api/v1/books")` already defines the base path.

---

### CURL — Verify GET all books

```bash
curl -i http://localhost:8080/api/v1/books
```

Expected: `HTTP/1.1 200` with a JSON array containing 3 books.

---

### TODO 2.2 — Map the GET by ID endpoint and handle 404

```java
@GetMapping("/{id}")
public ResponseEntity<Book> getBookById(@PathVariable Long id) {
    Optional<Book> book = repository.findById(id);
    return book.map(ResponseEntity::ok)
               .orElse(ResponseEntity.notFound().build());
}
```

**Why:** `@GetMapping("/{id}")` appends a path variable segment to the
base path. `@PathVariable` binds the `{id}` segment to the method
parameter. `ResponseEntity.notFound().build()` produces a `404` with no
body, which correctly signals that the resource does not exist.

---

### CURL — Verify GET by ID (found)

```bash
curl -i http://localhost:8080/api/v1/books/1
```

Expected: `HTTP/1.1 200`

---

### CURL — Verify GET by ID (not found)

```bash
curl -i http://localhost:8080/api/v1/books/999
```

Expected: `HTTP/1.1 404`

---

### REFLECT 2.1

Why does the API return `404` instead of an empty response when a book
is not found?

**Answer:** `404` tells the caller that nothing exists at that
identifier. An empty `200` is ambiguous — the caller cannot distinguish
"this book has no data" from "this book does not exist." `404` enables
the caller to branch correctly (e.g., show a "not found" UI) without
inspecting the body.

---

## Section 3 — Filtered GET with Query Parameters

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

---

### TODO 3.1 — Map the genre filter endpoint

```java
@GetMapping
public List<Book> getBooksByGenre(@RequestParam(required = false) String genre) {
    if (genre != null) {
        return repository.findByGenre(genre);
    }
    return repository.findAll();
}
```

**Why:** `@RequestParam(required = false)` makes `genre` optional. When
it is absent the method returns all books, matching the behavior of
`getAllBooks()`. Spring resolves which `@GetMapping` handler to call
based on the presence of the query parameter.

---

### TODO 3.2 — Complete this curl command

```bash
curl -i "http://localhost:8080/api/v1/books?genre=sci-fi"
```

**Why:** Query parameters follow `?` and use `key=value` syntax. The
URL is quoted in the shell to prevent `?` and `&` from being
interpreted as shell special characters.

---

### CURL — Verify filtered GET

```bash
curl -i "http://localhost:8080/api/v1/books?genre=sci-fi"
```

Expected: `HTTP/1.1 200` with only the Dune entry.

```bash
curl -i "http://localhost:8080/api/v1/books?genre=mystery"
```

Expected: `HTTP/1.1 200` with an empty array.

---

### REFLECT 3.1

When would you put a filter value in the path versus in a query
parameter?

**Answer:** Path parameters identify a specific resource
(`/books/42`). Query parameters filter, sort, or paginate a
collection (`/books?genre=sci-fi&sort=title`). The convention: if
removing the value would make the URL meaningless, it belongs in the
path. If the URL is still valid without it, it belongs in the query
string.

---

## Section 4 — Write Operations: POST, PUT, DELETE

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

---

### TODO 4.1 — Create a book (POST)

```java
@PostMapping
public ResponseEntity<Book> createBook(@RequestBody Book book) {
    Book saved = repository.save(book);
    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
}
```

**Why:** `@PostMapping` maps to `POST /api/v1/books`. `@RequestBody`
deserializes the JSON payload into a `Book` object. `HttpStatus.CREATED`
(201) signals that a new resource was created — distinct from `200`,
which means the request succeeded but nothing was necessarily created.

---

### CURL — Verify POST

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{"title":"The Hobbit","author":"J.R.R. Tolkien","genre":"fantasy"}'
```

Expected: `HTTP/1.1 201`

---

### TODO 4.2 — Update a book (PUT)

```java
@PutMapping("/{id}")
public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
    Optional<Book> updated = repository.update(id, book);
    return updated.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
}
```

**Why:** `@PutMapping("/{id}")` maps to the specific resource. PUT
replaces the full resource — it is idempotent because sending the same
payload repeatedly always produces the same state. `404` is returned
when the resource to update does not exist.

---

### CURL — Verify PUT (found)

```bash
curl -i -X PUT http://localhost:8080/api/v1/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"The Pragmatic Programmer (2nd Ed.)","author":"David Thomas","genre":"technology"}'
```

Expected: `HTTP/1.1 200`

---

### CURL — Verify PUT (not found)

```bash
curl -i -X PUT http://localhost:8080/api/v1/books/999 \
  -H "Content-Type: application/json" \
  -d '{"title":"Ghost Book","author":"Nobody","genre":"fiction"}'
```

Expected: `HTTP/1.1 404`

---

### TODO 4.3 — Delete a book (DELETE)

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
    repository.delete(id);
    return ResponseEntity.noContent().build();
}
```

**Why:** `@DeleteMapping("/{id}")` maps to the specific resource.
`204 No Content` is the correct status for a successful delete — there
is no resource left to return in the body.

---

### TODO 4.4 — Complete this curl command

```bash
curl -i -X DELETE http://localhost:8080/api/v1/books/2
```

**Why:** DELETE requires no request body. The resource to delete is
identified entirely by the path.

---

### REFLECT 4.1

PUT is described as idempotent. What does that mean in practice?

**Answer:** Idempotent means the result is the same no matter how many
times you make the same request. Sending `PUT /books/1` with the same
payload five times leaves the resource in the same final state as
sending it once. POST is not idempotent — each call creates a new
resource.

---

### REFLECT 4.2

DELETE returns `204 No Content` rather than `200 OK`. Why?

**Answer:** `204` signals success with no response body, which is
semantically correct after a deletion — there is nothing left to
describe. Returning `200` with the deleted resource in the body is
technically valid but forces the server to hold onto data just long
enough to return it, and it implies the resource still exists in some
form.

---

## Section 5 — Authentication Guard

**File:** `src/main/java/com/apiTraining/demo/filter/ApiKeyFilter.java`

---

### TODO 5.1 — Extract the API key from the request header

```java
String providedKey = request.getHeader("X-API-Key");
```

**Why:** `getHeader()` returns the value of the named header, or `null`
if the header is absent. Naming the header `X-API-Key` is a convention
— the `X-` prefix historically signified a custom, non-standard header.

---

### TODO 5.2 — Reject requests with a missing or invalid key

```java
if (providedKey == null || !providedKey.equals(configuredKey)) {
    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or missing API key");
    return;
}
```

**Why:** `sendError` writes the status code and message to the response
and marks it as committed. `return` stops the filter chain — without
it, execution would continue to the controller and the request would
succeed despite the failed key check.

---

### CURL — Verify 401 (missing key)

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Unauthorized Book","author":"Hacker","genre":"crime"}'
```

Expected: `HTTP/1.1 401`

---

### TODO 5.3 — Complete this curl command

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "X-API-Key: training-secret-key" \
  -d '{"title":"Authorized Book","author":"Valid Author","genre":"fiction"}'
```

**Why:** The header name must match exactly what the filter reads
(`X-API-Key`). The value must match what is in `application.properties`
(`training-secret-key`).

---

### REFLECT 5.1

The filter performs authentication. Where would authorization fit in?

**Answer:** Authentication answers "who are you?" — the filter verifies
the caller has a valid key. Authorization answers "what are you allowed
to do?" — for example, a rule that only certain keys may DELETE books,
while others may only read. Authorization typically runs after
authentication, inside the controller or a separate authorization layer.

---

### REFLECT 5.2

Why is the API key in `application.properties` safer than hardcoding it
in the filter?

**Answer:** Hardcoded secrets are committed to version control and
visible to anyone with repo access. Externalizing them to a config file
means the value can be changed per environment (dev vs. prod) without
touching code. In production the next step is a secrets manager (e.g.,
Azure Key Vault, AWS Secrets Manager) so the value is never stored in
any file at all.

---

## Section 6 — Request Validation

---

### TODO 6.1 — Add validation constraints to the Book model

```java
// In Book.java
import jakarta.validation.constraints.NotBlank;

@NotBlank(message = "Title is required")
private String title;

@NotBlank(message = "Author is required")
private String author;
```

**Why:** `@NotBlank` rejects `null`, empty strings, and whitespace-only
strings. Validation is declared on the model so the constraints live
alongside the data definition rather than scattered across controllers.

---

### TODO 6.2 — Activate validation on the request body

```java
public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
```

**Why:** `@Valid` triggers Bean Validation on the annotated parameter.
Without it, the `@NotBlank` annotations on `Book` are defined but never
evaluated.

---

### CURL — Verify 400 on bad input

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "X-API-Key: training-secret-key" \
  -d '{"title":"","author":"","genre":"fiction"}'
```

Expected: `HTTP/1.1 400`

---

### REFLECT 6.1

`400 Bad Request` vs `422 Unprocessable Entity` for validation failures.

**Answer:** `400` means the server could not understand the request
(malformed syntax, missing required fields). `422` means the server
understood the request but the data failed semantic validation (correct
structure, invalid values). In practice many APIs use `400` for both.
`422` is more precise and more informative to a caller who needs to
distinguish "I sent garbage" from "I sent valid JSON that failed a
business rule."

---

## Section 7 — Local Logging

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

---

### TODO 7.1 — Log when a book is not found

```java
Optional<Book> book = repository.findById(id);
if (book.isEmpty()) {
    log.info("Book not found for id: {}", id);
}
return book.map(ResponseEntity::ok)
           .orElse(ResponseEntity.notFound().build());
```

**Why:** `log.info("message: {}", value)` uses SLF4J's parameterized
logging — the `{}` placeholder is substituted only if the log level is
active, avoiding unnecessary string concatenation.

---

### TODO 7.2 — Log when a book is created

```java
Book saved = repository.save(book);
log.info("Book created — id: {}, title: {}", saved.getId(), saved.getTitle());
return ResponseEntity.status(HttpStatus.CREATED).body(saved);
```

**Why:** Logging the id and title gives operators enough context to
trace a creation event without logging the full object (which could
contain sensitive fields in a real system).

---

### SETUP — Trigger the log statements and observe the output

```bash
curl -i http://localhost:8080/api/v1/books/999
```

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "X-API-Key: training-secret-key" \
  -d '{"title":"Foundation","author":"Isaac Asimov","genre":"sci-fi"}'
```

---

### REFLECT 7.1

What would a structured log entry look like for the "book not found" event?

**Answer:** A structured log adds machine-readable key-value fields
alongside the message:

```json
{
  "timestamp": "2026-05-26T14:32:01Z",
  "level": "INFO",
  "logger": "BookController",
  "message": "Book not found",
  "bookId": 999,
  "traceId": "abc123",
  "service": "api-training-demo"
}
```

Fields like `bookId` and `traceId` let you filter and aggregate across
thousands of log lines in tools like Datadog without parsing free-text
strings.

---

## Section 8 — Write Tests

**File:** `src/test/java/com/apiTraining/demo/BookControllerTest.java`

`@SpringBootTest` loads the full application context — controller,
filter, and repository. `MockMvc` simulates HTTP requests without
starting a real server.

---

### SETUP — Run the existing test

```bash
mvn test
```

Expected: `Tests run: 2, Failures: 0, Errors: 0`
(`DemoApplicationTests.contextLoads` + `BookControllerTest.applicationContextLoads`)

These two pass before any TODOs are complete. After finishing Sections
2–7, your three new tests in TODOs 8.1–8.3 will bring the total to 4.

---

### TODO 8.1 — Write a 404 test

```java
@Test
void getBookById_notFound_returns404() throws Exception {
    mockMvc.perform(get("/api/v1/books/999"))
            .andExpect(status().isNotFound());
}
```

**Why:** `status().isNotFound()` asserts `HTTP 404`. MockMvc lets you
assert on status, headers, and body without a running server, keeping
tests fast and deterministic.

---

### TODO 8.2 — Write a 401 test

```java
@Test
void createBook_missingApiKey_returns401() throws Exception {
    mockMvc.perform(post("/api/v1/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Test\",\"author\":\"Author\",\"genre\":\"fiction\"}"))
            .andExpect(status().isUnauthorized());
}
```

**Why:** No `X-API-Key` header is added, so the filter rejects the
request before it reaches the controller. `status().isUnauthorized()`
asserts `HTTP 401`.

---

### TODO 8.3 — Write a 200 happy-path test

```java
@Test
void getAllBooks_returns200() throws Exception {
    mockMvc.perform(get("/api/v1/books"))
            .andExpect(status().isOk());
}
```

**Why:** This is the positive-path assertion — confirming that a valid,
unauthenticated GET request succeeds with `200`. Together with the 404
and 401 tests, you now have coverage of the three most important
response branches in this API.

---

### SETUP — Run the full test suite

```bash
mvn test
```

Expected: `Tests run: 4, Failures: 0, Errors: 0`

---

### REFLECT 8.1

Is `@SpringBootTest` a unit test or an integration test?

**Answer:** It is an integration test — it loads the full application
context including the filter, controller, and repository. A pure unit
test would instantiate only `BookController`, mock the repository with
something like Mockito, and test the controller logic in isolation. Unit
tests run faster and pinpoint failures more precisely; integration tests
catch problems that arise from components interacting.

---

## Stretch Tasks

- Add `GET /api/v1/books?author=...` filter (mirrors Section 3)
- Add a `PATCH /api/v1/books/{id}` endpoint for partial updates — how
  does idempotency compare to PUT?
- Add an `@ExceptionHandler` that returns a structured JSON error body
  on validation failure instead of Spring's default response
- Write a third test: POST with a valid key and valid body, assert `201`
  and that the response body contains the title you sent
