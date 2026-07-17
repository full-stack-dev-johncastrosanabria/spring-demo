package com.john.springdemo.repository;

import com.john.springdemo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * ============================================================================
 * REPOSITORY LAYER (a.k.a. the "data access layer" / DAO)
 * ============================================================================
 *
 * WHY this layer exists:
 * The repository is the ONLY layer that talks to the database. Everything above
 * it works with Java objects and never sees SQL. This isolates persistence
 * concerns so the rest of the app is unaware of MySQL specifics.
 *
 * WHY it is just an interface with no code:
 * Spring Data JPA generates the implementation at runtime. By extending
 * JpaRepository<Product, Long> we declare "this repository manages Product
 * entities whose primary key type is Long", and we instantly inherit a full
 * set of CRUD methods without writing any implementation:
 *
 *   - findAll()            -> SELECT * FROM products
 *   - findById(Long id)    -> SELECT ... WHERE Id = ?   (returns Optional)
 *   - save(Product p)      -> INSERT (new) or UPDATE (existing)
 *   - delete(Product p)    -> DELETE
 *   - count(), existsById(), and many more.
 *
 * HOW to extend it:
 * You can add "derived query methods" simply by declaring their signature and
 * Spring will build the query from the method name, e.g.:
 *
 *     List<Product> findByNameContainingIgnoreCase(String term);
 *     List<Product> findByStockGreaterThan(Integer min);
 *
 * For anything complex, annotate a method with @Query and write JPQL or SQL.
 *
 * NOTE: @Repository is optional here — Spring Data auto-detects interfaces that
 * extend JpaRepository and registers them as beans, and it also translates
 * low-level persistence exceptions into Spring's DataAccessException hierarchy.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
