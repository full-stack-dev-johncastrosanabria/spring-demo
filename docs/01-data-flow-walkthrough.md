# 01 · Data Flow Through the Architecture

This guide traces a request end-to-end through the exact packages in this
project. Understanding this flow is the single most important thing for a junior
Spring developer.

## The mental model

Each layer has **one job** and only ever talks to the layer directly below it:

```
controllers  →  service  →  repository  →  (Hibernate)  →  MySQL
   (web)       (logic)       (data)                        (storage)
```

A request never "skips" a layer. The controller does not touch the repository;
the service does not touch HTTP. This separation is what keeps each piece small,
testable, and replaceable.

---

## Walkthrough A — Reading one product: `GET /api/products/5`

### Step 1 — Controller receives the HTTP request
File: `controllers/ProductController.java`

```java
@GetMapping("/{id}")
public Product getById(@PathVariable Long id) {
    return productService.getById(id);
}
```

- Spring matches the URL `/api/products/5` to this method.
- `@PathVariable` extracts `5` and binds it to `id`.
- The controller does **no work itself** — it delegates to the service.

### Step 2 — Service applies business rules
File: `service/ProductService.java`

```java
public Product getById(Long id) {
    return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
}
```

- Calls the repository.
- Enforces the rule "missing id ⇒ 404" by throwing a custom exception instead of
  returning `null`.

### Step 3 — Repository queries the database
File: `repository/ProductRepository.java`

```java
public interface ProductRepository extends JpaRepository<Product, Long> { }
```

- `findById` is inherited from `JpaRepository` — you write **zero** code.
- Spring Data + Hibernate generate and run:
  `SELECT ... FROM products WHERE Id = 5`.

### Step 4 — Hibernate maps the row to the Entity
File: `entity/Product.java`

- Hibernate turns the returned row into a `Product` object, mapping each column
  (`Id`, `Name`, `Price`…) to a field via the `@Column` annotations.

### Step 5 — The response travels back up
- Repository → returns `Optional<Product>` to the service.
- Service → unwraps it (or throws 404) and returns `Product` to the controller.
- Controller → returns `Product`; because of `@RestController`, Jackson
  serializes it to JSON and writes it to the HTTP response.

```json
{ "id": 5, "name": "Keyboard", "description": "...", "price": 49.90, "stock": 12, "createdAtUtc": "2026-07-16T10:00:00" }
```

---

## Walkthrough B — Creating a product: `POST /api/products`

Request body:
```json
{ "name": "Mouse", "description": "Wireless", "price": 19.99, "stock": 50 }
```

1. **Controller** (`create`) — `@Valid @RequestBody` deserializes the JSON into a
   `ProductRequestDto` and validates it (blank name / non-positive price are
   rejected with a 400 before any logic runs).
2. **Service** (`create`) — maps the DTO onto a new `Product` via the entity's
   `@Builder`. The DTO has no `id`, so the client cannot choose the primary key;
   the service then calls `save`.
3. **Repository** (`save`) — because `id` is null, Hibernate runs an
   `INSERT INTO products (...)`. MySQL auto-generates the `Id` (and the
   `CreatedAtUtc` default), and Hibernate reads the generated values back.
4. The fully populated `Product` (now with `id` and `createdAtUtc`) is returned
   up to the client as JSON.

> Note the `insertable=false` on `createdAtUtc` in the entity: Hibernate never
> writes that column, letting the **database** own the timestamp.

---

## Walkthrough C — The unhappy path: `GET /api/products/9999` (missing)

1. Controller → Service → Repository `findById(9999)` returns an empty
   `Optional`.
2. Service calls `orElseThrow(...)` → a `ResourceNotFoundException` is thrown.
3. The exception propagates **up and out** of the normal flow.
4. `exception/GlobalExceptionHandler` catches it and returns a clean 404:

```json
{ "status": 404, "error": "Not Found", "message": "Producto no encontrado con id: 9999", "timestamp": "..." }
```

See [Global Exception Handling](04-global-exception-handling.md) for details.

---

## Why this structure? (the payoff)

| Benefit         | How the layering delivers it                                   |
| --------------- | -------------------------------------------------------------- |
| Testability     | Unit-test the service with a mock repository — no HTTP, no DB.  |
| Changeability   | Swap MySQL for Postgres: only config/repository concerns change.|
| Consistency     | Business rules live in one place (service), used by any caller. |
| Clean errors    | One handler formats every error the same way.                   |
