package com.john.springdemo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * ENTITY LAYER (the JPA / database model)
 * ============================================================================
 *
 * WHY this class exists:
 * An Entity is the Java representation of a DATABASE TABLE. Each instance maps
 * to one row, and each field maps to one column. JPA/Hibernate uses this class
 * to translate between objects and rows (Object-Relational Mapping, "ORM").
 *
 * IMPORTANT distinction (see docs/03-layered-architecture-best-practices.md):
 * An Entity is an INTERNAL, persistence-oriented model. It is generally NOT the
 * ideal shape to expose directly over the API — that is what DTOs are for. This
 * project currently exposes the entity for simplicity; the DTO in the dto
 * package shows the recommended separation.
 *
 * -------------------------- JPA ANNOTATIONS --------------------------
 * @Entity  -> marks this class as a JPA entity that Hibernate should manage.
 * @Table(name = "products") -> maps the entity to the "products" table.
 *
 * -------------------------- LOMBOK ANNOTATIONS -----------------------
 * Lombok generates boilerplate at COMPILE time so we do not hand-write it:
 * @Getter / @Setter    -> generate get/set methods for every field.
 * @NoArgsConstructor    -> generate a no-args constructor (REQUIRED by JPA,
 *                          which instantiates entities reflectively).
 * @AllArgsConstructor   -> generate a constructor with all fields.
 * @Builder              -> enable the fluent builder pattern:
 *                          Product.builder().name("X").price(...).build().
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /**
     * PRIMARY KEY.
     * @Id                     -> marks this field as the table's primary key.
     * @GeneratedValue(IDENTITY) -> the DB generates the value on INSERT using an
     *                            AUTO_INCREMENT column. A null id therefore means
     *                            "new row" (this is why the service nulls the id
     *                            before creating).
     * @Column(name = "Id")    -> maps to the "Id" column (explicit because the
     *                            physical naming strategy is standard, not snake_case).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    /** Product name. nullable = false adds a NOT NULL constraint at the DB level. */
    @Column(name = "Name", nullable = false)
    private String name;

    /** Optional free-text description (nullable). */
    @Column(name = "Description")
    private String description;

    /**
     * Price.
     * BigDecimal (not double!) is used for money to avoid floating-point rounding.
     * precision = 10, scale = 2 -> up to 10 total digits with 2 after the decimal,
     * i.e. DECIMAL(10,2) in MySQL.
     */
    @Column(name = "Price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** Units in stock. */
    @Column(name = "Stock", nullable = false)
    private Integer stock;

    /**
     * Creation timestamp, owned by the DATABASE, not the application.
     *
     * insertable = false, updatable = false tell Hibernate to NEVER write this
     * column. The database is expected to populate it (e.g. via a DEFAULT
     * CURRENT_TIMESTAMP), and Hibernate only READS it back. This is why the
     * service never sets createdAtUtc.
     */
    @Column(name = "CreatedAtUtc", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAtUtc;
}
