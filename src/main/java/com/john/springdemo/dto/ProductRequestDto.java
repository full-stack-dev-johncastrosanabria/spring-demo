package com.john.springdemo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * ============================================================================
 * DTO LAYER (Data Transfer Object) — the API "contract" for incoming data
 * ============================================================================
 *
 * WHY a DTO exists (and why it is NOT the same as the Entity):
 * A DTO defines the exact shape of data that crosses the API boundary. Using a
 * dedicated request object — instead of exposing the JPA Entity directly — gives
 * you several concrete benefits:
 *
 *   1. SECURITY: clients cannot set fields they should not control (id,
 *      createdAtUtc). The DTO simply does not expose them.
 *   2. VALIDATION: request rules (below) live on the DTO, keeping the Entity a
 *      clean persistence model.
 *   3. DECOUPLING: the API contract can stay stable even if the database schema
 *      changes, and vice versa.
 *
 * -------------------------- BEAN VALIDATION -------------------------
 * These jakarta.validation constraints are enforced by Hibernate Validator when
 * a controller method annotates the parameter with @Valid. Each has a custom
 * message returned to the client on failure:
 *
 *   @NotBlank    -> String must be non-null AND contain non-whitespace text.
 *   @NotNull     -> value must not be null (used for numbers/objects).
 *   @DecimalMin(inclusive = false) -> price must be strictly greater than 0.
 *   @PositiveOrZero -> stock must be >= 0.
 *
 * HOW it is wired up (see docs/03-layered-architecture-best-practices.md):
 * The controller accepts this DTO instead of the entity:
 *
 *     @PostMapping
 *     public Product create(@Valid @RequestBody ProductRequestDto dto) { ... }
 *
 * The service then maps the DTO onto a Product entity. If validation fails,
 * Spring throws MethodArgumentNotValidException, which GlobalExceptionHandler
 * catches and returns as a 400 with a field-level "fields" map of error messages.
 */
public class ProductRequestDto {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    private String description;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal price;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stock;

    // Plain getters/setters. (This DTO does not use Lombok so juniors can see
    // exactly what @Getter/@Setter generate on the entity side.)

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
