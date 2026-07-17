package com.john.springdemo.controllers;

import com.john.springdemo.dto.ProductRequestDto;
import com.john.springdemo.entity.Product;
import com.john.springdemo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ============================================================================
 * CONTROLLER LAYER (a.k.a. the "API layer" / "web layer")
 * ============================================================================
 *
 * WHY this layer exists:
 * The controller is the ENTRY DOOR of the application from the outside world.
 * Its ONLY responsibilities are:
 *   1. Map incoming HTTP requests (verb + URL) to Java methods.
 *   2. Deserialize the request body (JSON -> Java object).
 *   3. Delegate the real work to the SERVICE layer.
 *   4. Serialize the result back to the client (Java object -> JSON).
 *
 * A controller should stay "thin": NO business rules, NO database access.
 * That keeps the web concerns separate from the logic, which makes both
 * easier to test and to change.
 *
 * @RestController = @Controller + @ResponseBody. It tells Spring that every
 * method's return value should be written directly into the HTTP response body
 * (serialized to JSON by Jackson) instead of being treated as a view name.
 *
 * @RequestMapping("/api/products") sets the BASE path for every endpoint in
 * this class, so the routes below are relative to "/api/products".
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    // The controller depends on the SERVICE, never directly on the repository.
    // 'final' guarantees this dependency is set once and never reassigned.
    private final ProductService productService;

    /**
     * CONSTRUCTOR INJECTION (the recommended DI style in Spring).
     *
     * WHY constructor injection instead of @Autowired on a field?
     *   - Dependencies are explicit and immutable (final).
     *   - The object can never exist in a half-initialized state.
     *   - It is trivial to unit-test: just pass a mock ProductService.
     *
     * Since Spring 4.3, when a class has a single constructor you do NOT even
     * need @Autowired — Spring injects the ProductService bean automatically.
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET /api/products  ->  return the full list of products.
     * @GetMapping (with no path) maps to the class-level base path.
     */
    @GetMapping
    public List<Product> getAll() {
        return productService.getAll();
    }

    /**
     * GET /api/products/{id}  ->  return a single product by its id.
     *
     * @PathVariable binds the {id} placeholder in the URL to the method
     * parameter. If the id does not exist, the service throws
     * ResourceNotFoundException, which the GlobalExceptionHandler turns into
     * a clean 404 response (see the exception package).
     */
    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    /**
     * POST /api/products  ->  create a new product.
     *
     * WHY a DTO instead of the entity (see docs/03-layered-architecture-best-practices.md):
     *   - @RequestBody deserializes the incoming JSON into a ProductRequestDto,
     *     which exposes ONLY the client-settable fields (name, description,
     *     price, stock) — never id or createdAtUtc. That closes off mass-
     *     assignment attacks by construction.
     *   - @Valid triggers the Bean Validation constraints declared on the DTO
     *     (@NotBlank, @DecimalMin, ...). If any fail, Spring throws
     *     MethodArgumentNotValidException BEFORE the service runs, and the
     *     GlobalExceptionHandler turns it into a 400 with field-level details.
     */
    @PostMapping
    public Product create(@Valid @RequestBody ProductRequestDto dto) {
        return productService.create(dto);
    }

    /**
     * PUT /api/products/{id}  ->  fully update an existing product.
     * Combines a @PathVariable (which product) with a @Valid @RequestBody DTO
     * (the new, validated values).
     */
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequestDto dto) {
        return productService.update(id, dto);
    }

    /**
     * DELETE /api/products/{id}  ->  delete a product.
     * Returns a simple confirmation message in the response body.
     */
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "Producto eliminado correctamente";
    }
}
