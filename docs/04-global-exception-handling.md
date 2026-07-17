# 04 · Global Exception Handling

A good API never leaks stack traces and always returns errors in a **consistent,
predictable shape**. This project achieves that with a single centralized handler
in the `exception/` package — no `try/catch` scattered across controllers.

## The two pieces

```
exception/
├── ResourceNotFoundException.java   → a custom, meaningful exception
└── GlobalExceptionHandler.java      → catches exceptions, returns clean JSON
```

## 1. The custom exception

File: `exception/ResourceNotFoundException.java`

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

- It extends **`RuntimeException`** (unchecked), so intermediate layers don't have
  to declare `throws` — the exception simply bubbles up.
- A named type makes the intent explicit and lets the handler map it precisely.

The service throws it when a lookup fails:

```java
return productRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
```

## 2. The global handler

File: `exception/GlobalExceptionHandler.java`

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) { ... }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) { ... }
}
```

### How it works

- **`@RestControllerAdvice`** registers this class as a *global* interceptor for
  exceptions thrown by any `@RestController`, and serializes its return values to
  JSON.
- **`@ExceptionHandler(SomeType.class)`** binds a method to an exception type.
- Spring always picks the **most specific** matching handler.
  `ResourceNotFoundException` → 404, `MethodArgumentNotValidException` → 400, and
  anything else falls through to the `Exception` catch-all → 500.

### The response shapes

`ResourceNotFoundException` → **404 Not Found**:
```json
{ "status": 404, "error": "Not Found", "message": "Producto no encontrado con id: 9999", "timestamp": "2026-07-16T10:00:00Z" }
```

Validation failure (`@Valid` on the DTO) → **400 Bad Request**, with a
per-field breakdown:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "La validación de los datos falló",
  "fields": {
    "name": "El nombre es obligatorio",
    "price": "El precio debe ser mayor a 0"
  },
  "timestamp": "2026-07-17T10:00:00Z"
}
```

Any unexpected exception → **500 Internal Server Error**:
```json
{ "status": 500, "error": "Internal Server Error", "message": "Ocurrió un error inesperado", "timestamp": "2026-07-17T10:00:00Z" }
```

> A `LinkedHashMap` is used to build the body so the JSON keys always appear in
> the same order.

## Security: why the 500 message is generic

The catch-all returns a fixed `"Ocurrió un error inesperado"` instead of
`ex.getMessage()`. Exposing raw exception text can leak SQL, class names, or file
paths to attackers (*information disclosure*). The pattern is:

- **Client** gets a safe, generic message.
- **Server logs** get the real exception (add logging in the handler — see below).

This is reinforced in `application.yaml`:
```yaml
server:
  error:
    include-message: never
    include-stacktrace: never
```

## Already implemented in this project

Both of these are now live in `GlobalExceptionHandler`:

1. **Server-side logging** in the generic handler, so the real cause is captured
   even though the client only sees the safe message:
   ```java
   private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
   // ...
   log.error("Unexpected error handling request", ex);
   ```

2. **Validation handling (400)**, which reads the field errors into a `fields`
   map:
   ```java
   @ExceptionHandler(MethodArgumentNotValidException.class)
   public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
       // collect ex.getBindingResult().getFieldErrors() into a fields map,
       // return HttpStatus.BAD_REQUEST (400)
   }
   ```

## Ideas to take it further

- Add an `X-Trace-Id` to each error body and log line to correlate a client
  report with the server log entry.
- Extract the repeated body-building into a small helper to keep handlers DRY.

## The takeaway

| Without global handling             | With `@RestControllerAdvice`            |
| ----------------------------------- | --------------------------------------- |
| Repetitive `try/catch` everywhere   | One place, zero controller clutter      |
| Inconsistent error JSON             | Uniform `{status,error,message,timestamp}` |
| Risk of leaking stack traces        | Controlled, safe messages               |
| Manual validation checks            | Declarative `@Valid` → automatic 400    |
