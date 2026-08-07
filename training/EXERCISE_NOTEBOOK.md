# Spring Boot API Training — Exercise Notebook

Work through this notebook top to bottom. Start the application before
Section 0 and keep it running throughout. Each section builds on the
last — do not skip ahead.

---

## Section 0 — Setup and Orientation

### SETUP — Compile and start the application

```bash
mvn spring-boot:run
```

Leave this running. Open a second terminal for curl commands.

---

### SETUP — Read the existing code

Open these files in your IDE and read through them before writing
anything:

- `src/main/java/com/apiTraining/demo/model/Book.java`
  The data model. Fields: `id`, `title`, `author`, `genre`.

- `src/main/java/com/apiTraining/demo/repository/BookRepository.java`
  An in-memory store pre-seeded with three books. All data operations
  are implemented here — you will not change this file.

- `src/main/java/com/apiTraining/demo/controller/BookController.java`
  Six method stubs. The class-level wiring is done. Your job is to
  finish each method.

- `src/main/java/com/apiTraining/demo/filter/ApiKeyFilter.java`
  A request filter that runs before every write operation. Partially
  complete — you will finish it in Section 5.

---

### REFLECT 0.1

The controller methods exist but none have HTTP mapping annotations yet.
What do you think happens if you try to call one of those endpoints
right now — before adding any annotations?

---

## Section 1 — curl Orientation

Before testing your endpoints, take a few minutes to understand the
tool you will use throughout this exercise.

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

Add `-i` to any curl command to see the full response including status
code and headers:

```bash
curl -i http://localhost:8080/api/v1/books
```

---

### TODO 1.1 — Complete this curl command

Fill in the blank so this command makes a GET request to retrieve all
books:

```bash
curl -X _______ http://localhost:8080/api/v1/books
```

---

### TODO 1.2 — Add the Content-Type header

Fill in the blank to tell the server you are sending JSON:

```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "_______: _______" \
  -d '{"title":"Test Book","author":"Test Author","genre":"fiction"}'
```

---

### REFLECT 1.1

What is the difference between a path parameter and a query parameter?
Write an example URL that uses both.

---

## Section 2 — GET Endpoints

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

---

### TODO 2.1 — Map the GET all books endpoint

Add the annotation that maps HTTP GET requests to `getAllBooks()`. The
base path `/api/v1/books` is already set at the class level — no
additional path is needed here.

```java
// Add your annotation on the line above this method
public List<Book> getAllBooks() {
    return repository.findAll();
}
```

---

### CURL — Verify GET all books

```bash
curl -i http://localhost:8080/api/v1/books
```

Expected: `HTTP/1.1 200` with a JSON array containing 3 books.

---

### TODO 2.2 — Map the GET by ID endpoint and handle 404

Three things to do in `getBookById()`:

1. Add the annotation that maps `GET /api/v1/books/{id}`
2. Annotate the `id` parameter to extract its value from the URL path
3. Replace `return null` with a `ResponseEntity` that returns the book
   with status `200` if found, or status `404` if not found

```java
// Add your annotations here
public ResponseEntity<Book> getBookById(Long id) {
    Optional<Book> book = repository.findById(id);
    return null; // replace this
}
```

---

### CURL — Verify GET by ID (found)

```bash
curl -i http://localhost:8080/api/v1/books/1
```

Expected: `HTTP/1.1 200` with a single book JSON object.

---

### CURL — Verify GET by ID (not found)

```bash
curl -i http://localhost:8080/api/v1/books/999
```

Expected: `HTTP/1.1 404`

---

### REFLECT 2.1

Why does the API return `404` instead of an empty response when a book
is not found? What does the status code communicate to the caller that
an empty `200` would not?

---

## Section 3 — Filtered GET with Query Parameters

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

---

### TODO 3.1 — Map the genre filter endpoint

Three things to do in `getBooksByGenre()`:

1. Add the annotation that maps `GET /api/v1/books` — same base path as
   `getAllBooks()`, distinguished by the presence of a query parameter
2. Annotate the `genre` parameter so it reads from the query string
3. Make the parameter optional so the endpoint works without it too

```java
// Add your annotations here
public List<Book> getBooksByGenre(String genre) {
    if (genre != null) {
        return repository.findByGenre(genre);
    }
    return repository.findAll();
}
```

---

### TODO 3.2 — Complete this curl command

Fill in the blank to filter books by genre:

```bash
curl -i "http://localhost:8080/api/v1/books?_______=_______"
```

---

### CURL — Verify filtered GET

```bash
curl -i "http://localhost:8080/api/v1/books?genre=sci-fi"
```

Expected: `HTTP/1.1 200` with only the Dune entry.

```bash
curl -i "http://localhost:8080/api/v1/books?genre=mystery"
```

Expected: `HTTP/1.1 200` with an empty array — not a 404.

---

### REFLECT 3.1

When would you put a filter value in the URL path versus in a query
parameter? Is there a convention, and how does your choice affect API
design?

---

## Section 4 — Write Operations: POST, PUT, DELETE

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

> Note: the authentication guard is not active yet. Write operations
> will succeed without a key until you complete Section 5.

---

### TODO 4.1 — Create a book (POST)

Three things to do in `createBook()`:

1. Add the annotation that maps POST requests to the base path
2. Annotate the `book` parameter to deserialize the JSON request body
3. Replace `return null` with a `ResponseEntity` that returns the saved
   book with status `201 Created`

```java
// Add your annotations here
public ResponseEntity<Book> createBook(Book book) {
    Book saved = repository.save(book);
    return null; // replace this
}
```

---

### CURL — Verify POST

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{"title":"The Hobbit","author":"J.R.R. Tolkien","genre":"fantasy"}'
```

Expected: `HTTP/1.1 201` with the created book and an assigned `id`.

---

### TODO 4.2 — Update a book (PUT)

Four things to do in `updateBook()`:

1. Add the annotation that maps PUT requests to `/api/v1/books/{id}`
2. Annotate `id` to extract it from the path
3. Annotate `book` to read it from the request body
4. Replace `return null` with a `ResponseEntity` that returns `200`
   with the updated book, or `404` if the book does not exist

```java
// Add your annotations here
public ResponseEntity<Book> updateBook(Long id, Book book) {
    Optional<Book> updated = repository.update(id, book);
    return null; // replace this
}
```

---

### CURL — Verify PUT (found)

```bash
curl -i -X PUT http://localhost:8080/api/v1/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"The Pragmatic Programmer (2nd Ed.)","author":"David Thomas","genre":"technology"}'
```

Expected: `HTTP/1.1 200` with the updated book.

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

Three things to do in `deleteBook()`:

1. Add the annotation that maps DELETE requests to `/api/v1/books/{id}`
2. Annotate `id` to extract it from the path
3. Replace `return null` with a `ResponseEntity` that returns `204 No
   Content` — no body

```java
// Add your annotations here
public ResponseEntity<Void> deleteBook(Long id) {
    repository.delete(id);
    return null; // replace this
}
```

---

### TODO 4.4 — Complete this curl command

Fill in the blanks to delete the book with id 2:

```bash
curl -i -X _______ http://localhost:8080/api/v1/books/_______
```

Then confirm the deletion:

```bash
curl -i http://localhost:8080/api/v1/books/2
```

Expected: `HTTP/1.1 204` on the delete, then `HTTP/1.1 404` on the
follow-up GET.

---

### REFLECT 4.1

PUT is described as idempotent. What does that mean in practice? What
would happen to the data if you sent the exact same PUT request five
times in a row?

---

### REFLECT 4.2

DELETE returns `204 No Content` rather than `200 OK`. Why? What would
it mean for the caller if DELETE returned `200` with the deleted book
in the response body?

---

## Section 5 — Authentication Guard

> [!WARNING]
> ⚠️ **Not production-ready authentication.** This section uses a static API
> key to illustrate how servlet filters work — header extraction, conditional
> logic, and short-circuiting the filter chain. It is intentionally simplified.
> In a real service you would not use a shared static key for authentication;
> instead you would integrate Spring Security with an OAuth2/JWT bearer token
> flow, where tokens carry identity, scopes, and expiry and are verified against
> an authorization server. The mechanics you learn here (reading headers,
> returning error responses, calling `filterChain.doFilter`) apply directly to
> that more complete approach.

**File:** `src/main/java/com/apiTraining/demo/filter/ApiKeyFilter.java`

The filter class is registered and already knows which HTTP methods to
protect (`POST`, `PUT`, `DELETE`). You need to write the key check.

---

### TODO 5.1 — Extract the API key from the request header

Replace the `null` assignment with code that reads the `X-API-Key`
header value from the incoming request:

```java
String providedKey = null; // replace this line
```

---

### TODO 5.2 — Reject requests with a missing or invalid key

Below your TODO 5.1 fix, add the logic that rejects the request if the
key is missing or wrong:

- Send a `401 Unauthorized` response
- Return immediately so the request does not reach the controller

```java
// Hint: response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or missing API key")
// Hint: call return after sending the error
```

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

Fill in the header name and value to authenticate the request. The API
key value is in `src/main/resources/application.properties`:

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "_______: _______" \
  -d '{"title":"Authorized Book","author":"Valid Author","genre":"fiction"}'
```

Expected: `HTTP/1.1 201`

---

### REFLECT 5.1

The filter performs authentication — it verifies who is making the
request. Where would authorization fit in, and how is that different?
Give an example of an authorization rule that could apply to this API.

---

### REFLECT 5.2

The API key lives in `application.properties`. Why is this safer than
hardcoding it directly in `ApiKeyFilter.java`? What would be the next
step in a real production service?

In production, static API keys are replaced with short-lived tokens issued
by an authorization server (e.g. Keycloak, Okta, or AWS Cognito) using the
OAuth2/OpenID Connect protocol. The client obtains a signed JWT, sends it
as a `Bearer` token in the `Authorization` header, and the service verifies
the signature and claims — without any shared secret. Spring Security's
`oauth2ResourceServer()` DSL handles this out of the box.

---

## Section 6 — Request Validation

**Files:**
- `src/main/java/com/apiTraining/demo/model/Book.java`
- `src/main/java/com/apiTraining/demo/controller/BookController.java`

Right now a POST with a blank title or missing author still succeeds.
Let's fix that.

---

### TODO 6.1 — Add validation constraints to the Book model

Open `Book.java` and add a constraint annotation above `title` and
`author` that rejects blank values. Import from
`jakarta.validation.constraints`:

```java
private String title;  // add constraint annotation above this field
private String author; // add constraint annotation above this field
```

---

### TODO 6.2 — Activate validation on the request body

Open `BookController.java` and add the annotation to `createBook()` that
triggers validation on the incoming request body:

```java
public ResponseEntity<Book> createBook(/* add annotation here */ Book book) {
```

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

Spring returns `400 Bad Request` for a validation failure. Some APIs
return `422 Unprocessable Entity` for the same scenario. What is the
practical difference, and which do you think is more informative to a
caller?

---

## Section 7 — Local Logging

**File:** `src/main/java/com/apiTraining/demo/controller/BookController.java`

The `log` object is already declared at the top of the controller using
SLF4J. You just need to use it.

**Log levels (lowest to highest severity):**
`DEBUG` → `INFO` → `WARN` → `ERROR`

Use `INFO` for normal operational events. Use `WARN` or `ERROR` for
problems. In this exercise use `INFO` throughout.

---

### TODO 7.1 — Log when a book is not found

Inside `getBookById()`, add an `INFO` log statement that fires when no
book is found. Include the requested `id` in the message:

```java
Optional<Book> book = repository.findById(id);
// add a log statement here for the not-found case — include the id value
```

---

### TODO 7.2 — Log when a book is created

Inside `createBook()`, add an `INFO` log statement after the book is
saved. Include the new book's `id` and `title` in the message:

```java
Book saved = repository.save(book);
// add a log statement here — include saved.getId() and saved.getTitle()
```

---

### SETUP — Trigger the log statements and observe the output

Restart the app (`Ctrl+C`, then `mvn spring-boot:run`), then run these
requests and watch the terminal where the application is running:

```bash
curl -i http://localhost:8080/api/v1/books/999
```

```bash
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -H "X-API-Key: training-secret-key" \
  -d '{"title":"Foundation","author":"Isaac Asimov","genre":"sci-fi"}'
```

Your log lines should appear in the application console.

---

### REFLECT 7.1

Your log messages are plain strings. What would a structured log entry
look like for the "book not found" event? What fields would you add
beyond the message text, and why would those fields matter when
searching logs across many services?

---

## Section 8 — Write Tests

**File:** `src/test/java/com/apiTraining/demo/BookControllerTest.java`

`@SpringBootTest` loads the full application context — controller,
filter, and repository. `MockMvc` simulates HTTP requests without
starting a real server.

One test is already written. Run it to confirm everything compiles:

### SETUP — Run the existing test

```bash
mvn test
```

Expected: `Tests run: 2, Failures: 0, Errors: 0`
(`DemoApplicationTests.contextLoads` + `BookControllerTest.applicationContextLoads`)

---

### TODO 8.1 — Write a 404 test

Add a test method that sends `GET /api/v1/books/999` and asserts the
response status is `404`:

```java
@Test
void getBookById_notFound_returns404() throws Exception {
    // your assertion here
    // Hint: mockMvc.perform(get("/api/v1/books/999"))
    //             .andExpect(status().isNotFound())
}
```

---

### TODO 8.2 — Write a 401 test

Add a test method that sends `POST /api/v1/books` with a valid JSON body
but no `X-API-Key` header, and asserts the response status is `401`:

```java
@Test
void createBook_missingApiKey_returns401() throws Exception {
    // your assertion here
    // Hint: mockMvc.perform(post("/api/v1/books")
    //                 .contentType(MediaType.APPLICATION_JSON)
    //                 .content("{\"title\":\"Test\",\"author\":\"Author\",\"genre\":\"fiction\"}"))
    //             .andExpect(status().isUnauthorized())
}
```

---

### TODO 8.3 — Write a 200 happy-path test

Add a test method that sends `GET /api/v1/books` and asserts the
response status is `200`:

```java
@Test
void getAllBooks_returns200() throws Exception {
    // your assertion here
    // Hint: mockMvc.perform(get("/api/v1/books")).andExpect(status().isOk())
}
```

---

### SETUP — Run the full test suite

```bash
mvn test
```

Expected: `Tests run: 4, Failures: 0, Errors: 0`

---

### REFLECT 8.1

`@SpringBootTest` with `MockMvc` exercises the controller, the filter,
and the repository together. Is that a unit test or an integration test?
What would a pure unit test of the controller look like, and what would
it not cover?

---

## Stretch Tasks

If you finish early, try one or more of these:

- Add `GET /api/v1/books?author=...` filter (mirrors Section 3)
- Add a `PATCH /api/v1/books/{id}` endpoint for partial updates — how
  does idempotency compare to PUT?
- Add an `@ExceptionHandler` that returns a structured JSON error body
  on validation failure instead of Spring's default response
- Write a third test: POST with a valid key and valid body, assert `201`
  and that the response body contains the title you sent
