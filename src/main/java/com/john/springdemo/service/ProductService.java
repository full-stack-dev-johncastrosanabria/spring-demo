package com.john.springdemo.service;

import com.john.springdemo.dto.ProductRequestDto;
import com.john.springdemo.entity.Product;
import com.john.springdemo.exception.ResourceNotFoundException;
import com.john.springdemo.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ============================================================================
 * SERVICE LAYER (a.k.a. the "business logic layer")
 * ============================================================================
 *
 * WHY this layer exists:
 * The service sits BETWEEN the controller and the repository. It is where the
 * application's rules and orchestration live, for example:
 *   - "creating a product must ignore any client-supplied id"
 *   - "updating a product must first verify it exists, else 404"
 *   - transaction boundaries, coordination across multiple repositories, etc.
 *
 * Keeping logic here (and out of the controller) means the same rules apply no
 * matter how the operation is triggered (REST call, scheduled job, message
 * consumer...). It also makes the logic unit-testable without any HTTP.
 *
 * @Service is a specialization of @Component. Functionally it registers this
 * class as a Spring bean so it can be injected into the controller; semantically
 * it documents that this bean holds business logic.
 */
@Service
public class ProductService {

    // The service depends on the REPOSITORY to talk to the database.
    // It never touches JDBC or SQL directly — that is the repository's job.
    private final ProductRepository productRepository;

    // Constructor injection — same rationale as in the controller.
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /** Return every product. Delegates to the Spring Data JPA findAll(). */
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    /**
     * Return one product or fail loudly.
     *
     * findById returns an Optional<Product>. Instead of returning null (which
     * would push a NullPointerException risk onto callers), we call
     * orElseThrow to raise a ResourceNotFoundException when nothing is found.
     * That exception is later translated into a 404 by GlobalExceptionHandler.
     */
    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }

    /**
     * Create a new product from a validated request DTO.
     *
     * The service maps the DTO (API contract) onto a fresh Product entity
     * (persistence model). Because the DTO has no id, the client can never
     * dictate the primary key — the design makes that class of bug impossible
     * rather than defending against it. With GenerationType.IDENTITY, a null id
     * tells Hibernate to INSERT a new row and let MySQL auto-generate the id;
     * createdAtUtc is likewise left for the database to populate.
     */
    public Product create(ProductRequestDto dto) {
        Product product = Product.builder()   // uses the entity's Lombok @Builder
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .build();

        return productRepository.save(product);
    }

    /**
     * Update an existing product from a validated request DTO.
     *
     * BUSINESS RULE: we first load the existing row (getById throws 404 if it
     * is missing), then copy the incoming fields onto it and save. Because the
     * loaded entity already has an id, save() performs an UPDATE rather than an
     * INSERT. Note we deliberately do NOT touch id or createdAtUtc — those are
     * managed by the database, not the client, and the DTO does not even expose
     * them.
     */
    public Product update(Long id, ProductRequestDto dto) {
        Product existing = getById(id);

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setStock(dto.getStock());

        return productRepository.save(existing);
    }

    /**
     * Delete a product.
     * We load it first (again reusing the 404 behavior of getById) so that
     * deleting a non-existent id returns a clean 404 instead of failing silently.
     */
    public void delete(Long id) {
        Product existing = getById(id);
        productRepository.delete(existing);
    }
}
