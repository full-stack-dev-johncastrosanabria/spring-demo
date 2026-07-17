# 03 · Layered Architecture Best Practices (DTO vs Entity)

The single most common design question juniors ask is: *"I already have a
`Product` entity — why would I create a separate `ProductRequestDto` that looks
almost identical?"* This guide answers that, using this project's own code.

## The golden rule

> **Entities are for the database. DTOs are for the API. Do not confuse the two.**

| Aspect      | Entity (`entity/Product`)              | DTO (`dto/ProductRequestDto`)         |
| ----------- | -------------------------------------- | ------------------------------------- |
| Purpose     | Maps to a DB table (persistence model) | Defines the API request/response shape |
| Annotations | `@Entity`, `@Table`, `@Column`, `@Id`  | `@NotBlank`, `@NotNull`, `@DecimalMin` |
| Owns        | `id`, `createdAtUtc` (DB-managed)      | Only client-settable fields           |
| Changes with| The database schema                    | The public API contract               |

## Why separate them? Three concrete reasons

### 1. Security — never let clients set fields they shouldn't
The entity has `id` and `createdAtUtc`. If you bind JSON directly to the entity,
a malicious client could send `{"id": 1, "createdAtUtc": "1999-01-01T00:00:00"}`
and attempt to overwrite protected fields (a class of bug known as *mass
assignment*). The DTO simply **does not expose** those fields, so the attack is
impossible.

### 2. Validation belongs at the boundary
Request rules ("name is required", "price > 0") describe the **API contract**,
not the database. Putting them on the DTO keeps the entity a clean persistence
model and runs validation *before* any business logic executes.

### 3. Decoupling — the API and DB can evolve independently
Rename a database column, split a table, add an internal audit field — none of it
should force a breaking change on your API clients, and vice versa. The DTO is the
stable contract in the middle.

---

## How THIS project applies the pattern

The write endpoints (`POST` and `PUT`) accept the **DTO**, validated with
`@Valid`, and the service maps it onto the entity. The two steps below are the
actual, wired-in implementation — not a hypothetical.

### Step 1 — Controller accepts the DTO and validates it
File: `controllers/ProductController.java`
```java
@PostMapping
public Product create(@Valid @RequestBody ProductRequestDto dto) {
    return productService.create(dto);
}
```
`@Valid` triggers the constraints on the DTO. Invalid input fails fast with a
`MethodArgumentNotValidException`, which the handler maps to a 400 — see guide 04.

### Step 2 — Service maps DTO → Entity
File: `service/ProductService.java`
```java
public Product create(ProductRequestDto dto) {
    Product product = Product.builder()   // uses the entity's @Builder
            .name(dto.getName())
            .description(dto.getDescription())
            .price(dto.getPrice())
            .stock(dto.getStock())
            .build();
    // id and createdAtUtc are intentionally NOT set — the DB manages them.
    return productRepository.save(product);
}
```
Because the DTO has no `id`, the old "force `id` to null" workaround is gone —
the design makes that bug impossible rather than guarding against it. (Read
endpoints still **return** the entity for simplicity; step 3 shows how to close
that gap too.)

### Step 3 (optional) — a response DTO
For symmetry, many teams also return a `ProductResponseDto` so the API response
shape is decoupled from the entity too. Small projects often skip this; large
ones rarely regret adding it.

---

## Layer responsibility cheat-sheet

| Layer         | ✅ Should                                  | ❌ Should not                          |
| ------------- | ----------------------------------------- | ------------------------------------- |
| Controller    | Parse HTTP, validate input, call service  | Contain business rules or SQL         |
| Service       | Business rules, orchestration, mapping    | Know about HTTP, format JSON errors   |
| Repository    | Persist/query data                        | Contain business rules                |
| Entity        | Model a DB table                          | Be exposed raw as the API contract    |
| DTO           | Define the API contract + validation      | Carry JPA annotations                 |

Keep each layer honest about its one job and the codebase stays easy to grow.
