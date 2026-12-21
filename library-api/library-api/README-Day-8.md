# Day 8 — Library Management REST API

A practical Spring Boot backend challenge focused on REST APIs, dependency injection, business logic and centralized exception handling. This project builds on Day 7's Servlet-based Student Management API.

## Tech stack

- Java 21, Maven, Spring Boot, Spring Web
- Spring MVC, Jackson (default JSON conversion), embedded servlet container
- In-memory `HashMap<Integer, Book>`; Postman for API testing

## What changed from Day 7?

| Day 7: Servlets                            | Day 8: Spring Boot                                                    |
|--------------------------------------------|-----------------------------------------------------------------------|
| `@WebServlet("/students/*")`               | `@RestController` + `@RequestMapping("/books")`                       |
| `doGet()`, `doPost()` etc.                 | `@GetMapping`, `@PostMapping` etc.                                    |
| Manual path parsing with `getPathInfo()`   | `@PathVariable` and automatic type conversion                         |
| Manual request parameter extraction        | `@RequestParam`                                                       |
| `gson.fromJson(req.getReader(), ...)`      | `@RequestBody` and HTTP message converters                            |
| `gson.toJson()` and response writer        | Automatic response serialization                                      |
| `resp.setStatus()`                         | `ResponseEntity`                                                      |
| Repeated try-catch blocks                  | `@ControllerAdvice` / `@RestControllerAdvice` and `@ExceptionHandler` |
| Create service manually in `init()`        | Spring-managed service and constructor injection                      |
| External Tomcat deployment in our exercise | Embedded server and executable application                            |
| Student CRUD                               | Book inventory and borrow/return business operations                  |

Spring MVC still uses the Servlet infrastructure. Spring Boot simplifies configuration and startup; it does not eliminate HTTP or Servlets.

## Architecture and request lifecycle

``` mermaid
flowchart TD
    A[Client / Postman] --> B[Servlet container]
    B --> C[DispatcherServlet]
    C --> D[Handler mapping and argument resolution]
    D --> E[BookController]
    E --> F[BookService]
    F --> G[HashMap]
    G --> F
    F --> E
    E --> H[HTTP message converter]
    H --> I[HTTP response]
    D -. Request binding error .-> J[GlobalExceptionHandler]
    E -. Propagated exception .-> J
    J --> H
```

The controller handles HTTP; the service implements business rules. The map is temporary storage, not a database or a separate repository layer.

## API endpoints

| Method | Endpoint                 | Successful status | Purpose                               |
|--------|--------------------------|------------------:|---------------------------------------|
| GET    | `/books`                 |               200 | List all books sorted by ID           |
| GET    | `/books?available=true`  |               200 | List books with available copies      |
| GET    | `/books?available=false` |               200 | List books with zero available copies |
| GET    | `/books/1`               |               200 | Retrieve book 1                       |
| POST   | `/books`                 |               201 | Create a book                         |
| POST   | `/books/1/borrow`        |               200 | Borrow one copy                       |
| POST   | `/books/1/return`        |               200 | Return one copy                       |

### Initial data

|  ID | Title            | Author        | Total | Available |
|----:|------------------|---------------|------:|----------:|
|   1 | Effective Java   | Joshua Bloch  |     5 |         5 |
|   2 | Clean Code       | Robert Martin |     3 |         3 |
|   3 | Spring in Action | Craig Walls   |     2 |         0 |

## Key lessons

### 1. IoC and dependency injection

`@Service` and `@RestController` are component stereotypes. When discovered by component scanning, Spring creates and manages their instances as beans. The controller receives its service instead of constructing it manually.

``` java
private final BookService service;

public BookController(BookService service) {
    this.service = service;
}
```

A single constructor is automatically selected for injection; `@Autowired` is optional in this case. Adding `@Autowired` to the constructor would not break `final`. Constructor injection supports required dependencies, final fields and easier testing. Manually constructed objects are not automatically Spring-managed beans.

### 2. @PathVariable vs @RequestParam

| Feature         | @PathVariable        | @RequestParam                                 |
|-----------------|----------------------|-----------------------------------------------|
| Source          | URI template segment | Request parameter (query string or form data) |
| Example         | `/books/2`           | `/books?available=true`                       |
| Typical use     | Identify a resource  | Filter, sort or paginate                      |
| In this project | `int id`             | Optional `Boolean available`                  |

``` java
@GetMapping("/{id}")
public ResponseEntity<Book> getBook(@PathVariable int id) { ... }

@GetMapping
public ResponseEntity<List<Book>> getAllBooks(
        @RequestParam(required = false) Boolean available) { ... }
```

`Boolean` allows three states: `null` (all books), `true` (available), `false` (unavailable). A primitive `boolean` cannot represent null. Explicit parameter names such as `@PathVariable("id")` and `@RequestParam(name = "available", required = false)` avoid reliance on compiler-retained parameter names.

### 3. @RequestBody, serialization and deserialization

Spring MVC resolves the controller argument and selects an HTTP message converter based on the target type and content type. Jackson normally converts JSON into the `BookRequest` record. On the way out, a converter serializes the returned Java object into JSON.

- Deserialization: JSON → Java object.
- Serialization: Java object → JSON.
- Malformed JSON or incompatible body types can trigger `HttpMessageNotReadableException` before the controller method executes.
- `@RequestBody` does not automatically enforce business validation. Day 8 validates manually in the service; Bean Validation is introduced in Day 9.

### 4. @Controller vs @RestController

`@RestController` combines `@Controller` and `@ResponseBody` semantics. A normal `@Controller` returning a String generally treats it as a view name; a REST controller writes it to the response body. A `@Controller` can also return `ResponseEntity` or use `@ResponseBody` explicitly.

### 5. ResponseEntity and HTTP status codes

The HTTP method does not uniquely determine the success status. POST can return 200 when performing a successful operation, 201 when creating a resource, or 204 when successful with no response body. 202 is appropriate when accepted for processing but not yet completed.

``` java
return new ResponseEntity<>(book, HttpStatusCode.valueOf(200));
// More concise alternative:
return ResponseEntity.ok(book);
// Creation:
return ResponseEntity.status(HttpStatus.CREATED).body(book);
```

| Status | Meaning in this project                                        |
|-------:|----------------------------------------------------------------|
|    200 | Successful retrieval, borrow or return                         |
|    201 | New book created                                               |
|    400 | Invalid request, malformed JSON or incompatible parameter type |
|    404 | Book not found                                                 |
|    409 | Operation conflicts with current inventory state               |

A 201 response can also include a Location header identifying the new resource. A 204 response must not contain a body.

### 6. Why POST for borrow and return instead of PUT?

Borrowing decrements the current count; returning increments it. Repeating the same successful request changes the inventory again. These are non-idempotent operations, so POST is appropriate for these action endpoints.

| Operation                           | Starting stock | First request | Second identical request |
|-------------------------------------|---------------:|--------------:|-------------------------:|
| POST borrow                         |              5 |             4 |                        3 |
| POST return                         |              3 |             4 |                        5 |
| Hypothetical PUT setting stock to 4 |              5 |             4 |                        4 |

Idempotency means the intended server-side effect of repeating an identical request is the same as performing it once. It does not require identical response status or body. PUT is intended to create or replace the target resource representation idempotently; it should not be used for a simple repeated increment/decrement operation. POST is not guaranteed idempotent, but an API can design particular POST operations to be idempotent. PATCH is not inherently idempotent either.

### 7. Centralized exception handling

`@RestControllerAdvice` combines `@ControllerAdvice` and `@ResponseBody`. It allows shared exception handlers across controllers. Spring MVC resolves matching `@ExceptionHandler` methods for exceptions during request processing, including many argument binding errors.

Our submitted implementation uses `@ControllerAdvice` with `ResponseEntity<ErrorResponse>` return values. This also works because ResponseEntity is handled as an HTTP response, not a view.

| Exception                           | Status |
|-------------------------------------|-------:|
| BookNotFoundException               |    404 |
| BookUnavailableException            |    409 |
| InvalidReturnException              |    409 |
| IllegalArgumentException            |    400 |
| HttpMessageNotReadableException     |    400 |
| MethodArgumentTypeMismatchException |    400 |

``` json
{"message": "No copies available"}
```

Advice does not catch every exception in the entire application (for example, unrelated background threads or filters). Unexpected server errors should not be disguised as client errors. Avoid exposing raw parser messages or internal details to clients.

### 8. Records, DTOs and business rules

- `Book` stores ID, title, author, total copies and available copies.
- `BookRequest` accepts only title, author and total copies; the server controls IDs and initial availability.
- `ErrorResponse` provides a consistent error structure.
- Records have final components; replace a Book with a new instance when updating inventory.
- Validate before modifying the map or consuming an ID. Failed registrations do not consume IDs.
- Maintain `0 <= availableCopies <= totalCopies`. Borrow only if a copy is available; return only if at least one copy is borrowed.
- Reuse `getBook(id)` inside borrow/return instead of repeating lookup logic. Return the newly created record rather than looking it up again.
- Streams support filtering and sorting; `Comparator.comparingInt(Book::id)` is a concise comparator.

### 9. Concurrency and race conditions

Spring beans are singleton-scoped by default, so multiple request threads can access the same service and map. With one copy left, both threads may read 1, pass validation, write 0 and report success. This is a lost update: two successful borrowers for one physical copy, even though stock is not negative.

Protecting only the map with `ConcurrentHashMap` does not make a multi-step read-check-update operation atomic. For an in-memory exercise, synchronize the relevant operations consistently. For database-backed systems, use suitable transactions and locking or atomic conditional updates. Concurrency protection was outside Day 8's required scope.

## Run locally

Use the project's Maven wrapper (`./mvnw spring-boot:run` on Linux/macOS or `mvnw.cmd spring-boot:run` on Windows), or `mvn spring-boot:run` with Maven installed. Default base URL: `http://localhost:8080`.

Example creation request:

``` http
POST /books
Content-Type: application/json

{"title":"Java Concurrency in Practice","author":"Brian Goetz","totalCopies":4}
```

Expected response: 201, ID 4 on a fresh instance, total and available copies both 4.

## Sequential test plan

|  \# | Request / operation        | Expected            |
|----:|----------------------------|---------------------|
|   1 | GET /books                 | 200, three books    |
|   2 | GET /books/1               | 200, Effective Java |
|   3 | GET /books/99              | 404                 |
|   4 | GET /books?available=true  | IDs 1, 2            |
|   5 | GET /books?available=false | ID 3                |
|   6 | POST /books/1/borrow       | 200, available 4    |
|   7 | POST /books/1/borrow       | 200, available 3    |
|   8 | POST /books/1/return       | 200, available 4    |
|   9 | POST /books/1/return       | 200, available 5    |
|  10 | POST /books/1/return       | 409                 |
|  11 | POST /books/3/borrow       | 409                 |
|  12 | POST /books/3/return       | 200, available 1    |
|  13 | POST /books/99/borrow      | 404                 |
|  14 | POST valid new book        | 201, ID 4           |
|  15 | POST blank title           | 400                 |
|  16 | POST zero copies           | 400                 |
|  17 | POST malformed JSON        | 400                 |
|  18 | GET /books/abc             | 400                 |
|  19 | GET /books?available=abc   | 400                 |
|  20 | POST another valid book    | 201, ID 5           |
|  21 | GET /books                 | 200, five books     |

## Interview revision questions and answers

1.  **Who creates the controller and service?** Spring's IoC container creates and manages discovered beans.
2.  **Why not use `new BookService()` in the controller?** Injection separates dependency creation from usage, enables testing and allows Spring-managed lifecycle and proxy-based features.
3.  **Why is @Autowired optional?** Spring automatically selects a bean's single constructor. Final fields are compatible with annotated or unannotated constructor injection.
4.  **PathVariable vs RequestParam?** A URI template segment versus a request parameter, respectively.
5.  **Controller vs RestController?** RestController adds response-body semantics; Controller typically supports view rendering but can also return HTTP bodies explicitly.
6.  **How does JSON become a Java object?** Spring MVC uses argument resolution and an HTTP message converter, normally Jackson for JSON.
7.  **How does RestControllerAdvice reduce boilerplate?** Shared exception handlers map matching request-processing exceptions to HTTP responses.
8.  **What if two users borrow the last copy?** Both can pass the check and overwrite stock with zero; protect the entire operation atomically.
9.  **Can POST return 200?** Yes. 201 indicates creation; 200 is suitable for successful borrow/return operations returning a representation.
10. **Why not PUT for borrowing?** Repeated decrements are not idempotent, unlike the intended semantics of PUT.
11. **Why use Boolean instead of boolean for filtering?** To distinguish an omitted filter from true and false.
12. **Why return 409 when no copies remain?** The request conflicts with the current resource state, rather than having an invalid format.
13. **Does a record make a service thread-safe?** No. Immutable records do not make shared map operations or compound updates atomic.
14. **Does Spring Boot replace Servlets?** No. In this Spring MVC application, DispatcherServlet runs on a servlet container and coordinates request processing.

## Completion and next steps

Day 8 completed for learning purposes. Manual review score: 9.5/10; all 21 original sequential test cases were predicted to pass, not actually executed by the reviewer. The project assumes the supplied model/exception classes, correct component scanning and parameter-name configuration.

Known limitations: in-memory data resets on restart; no database, repository layer, authentication, individual loan tracking, or concurrency protection. The snippets above include illustrative improvements and are not a claim that the submitted code already contains them.

Next: Day 9 — repository layer, Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@NotNull`, `@Min`), field-specific errors and response DTOs. Day 10 introduces database persistence.
