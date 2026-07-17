package com.john.springdemo.exception;

/**
 * ============================================================================
 * CUSTOM DOMAIN EXCEPTION
 * ============================================================================
 *
 * WHY a custom exception:
 * A dedicated exception type makes the intent explicit ("this resource does not
 * exist") and lets the GlobalExceptionHandler map it precisely to a 404. That is
 * far cleaner than throwing a generic RuntimeException and trying to guess the
 * cause later.
 *
 * WHY extend RuntimeException (unchecked) instead of Exception (checked):
 * Unchecked exceptions do not force every caller to declare/handle them, which
 * keeps the service and controller code clean. The exception simply propagates
 * up until the @RestControllerAdvice catches it. This is the idiomatic approach
 * in Spring applications.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        // Pass the human-readable message up to RuntimeException so it is
        // available via ex.getMessage() inside the exception handler.
        super(message);
    }
}
