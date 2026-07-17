package com.john.springdemo.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ============================================================================
 * GLOBAL EXCEPTION HANDLING (cross-cutting concern)
 * ============================================================================
 *
 * WHY this class exists:
 * Without centralized handling, every controller would need try/catch blocks to
 * turn exceptions into HTTP responses — repetitive and inconsistent. This class
 * catches exceptions thrown ANYWHERE in the application and converts them into
 * clean, uniform JSON error responses with the correct HTTP status code.
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody. It registers this
 * class as a GLOBAL interceptor for exceptions across all @RestControllers, and
 * ensures the returned bodies are serialized to JSON.
 *
 * Each @ExceptionHandler method binds to a specific exception type. Spring picks
 * the MOST SPECIFIC matching handler, so ResourceNotFoundException is handled by
 * the first method, while everything else falls through to the generic handler.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // A logger so we can record the REAL error server-side, even when we return
    // a deliberately generic message to the client.
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles the domain-specific "not found" case.
     *
     * The service throws ResourceNotFoundException when an id does not exist;
     * here we translate that into a 404 Not Found with a structured body.
     * We use a LinkedHashMap so the JSON keys appear in a predictable order.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 404);
        body.put("error", "Not Found");
        body.put("message", ex.getMessage()); // safe, developer-controlled message
        body.put("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Handles Bean Validation failures (triggered by @Valid on the request DTO).
     *
     * When a field constraint fails (e.g. blank name, price <= 0), Spring throws
     * MethodArgumentNotValidException. We translate it into a 400 Bad Request and
     * include a "fields" map of {fieldName -> message} so the client knows
     * exactly what to fix. The messages come from the constraints declared on
     * ProductRequestDto.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            // If a field somehow has two errors, keep the first (putIfAbsent).
            fields.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 400);
        body.put("error", "Bad Request");
        body.put("message", "La validación de los datos falló");
        body.put("fields", fields);
        body.put("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Catch-all safety net for any UNEXPECTED exception.
     *
     * SECURITY NOTE: we deliberately return a generic message ("Ocurrió un error
     * inesperado") rather than ex.getMessage(). Leaking internal exception
     * details (stack traces, SQL, class names) to clients is an information-
     * disclosure risk. The real error should be LOGGED server-side instead.
     *
     * Because this handles the broad Exception type, it only runs when no more
     * specific handler matches.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        // Log the full exception server-side for debugging; the client only ever
        // sees the safe, generic message below.
        log.error("Unexpected error handling request", ex);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 500);
        body.put("error", "Internal Server Error");
        body.put("message", "Ocurrió un error inesperado");
        body.put("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
