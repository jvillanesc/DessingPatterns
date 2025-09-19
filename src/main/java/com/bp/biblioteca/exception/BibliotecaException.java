package com.bp.biblioteca.exception;

/**
 * Custom exception for library-specific errors.
 * 
 * This class demonstrates proper exception handling design by:
 * - Extending RuntimeException for unchecked exceptions
 * - Providing meaningful error messages
 * - Supporting exception chaining
 * - Following Clean Code principles
 */
public class BibliotecaException extends RuntimeException {
    
    /**
     * Constructs a new BibliotecaException with the specified detail message.
     * 
     * @param message The detail message
     */
    public BibliotecaException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new BibliotecaException with the specified detail message and cause.
     * 
     * @param message The detail message
     * @param cause The cause of the exception
     */
    public BibliotecaException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Exception thrown when a book is not found.
 */
class BookNotFoundException extends BibliotecaException {
    public BookNotFoundException(String message) {
        super(message);
    }
    
    public BookNotFoundException(Long id) {
        super("Libro no encontrado con ID: " + id);
    }
}

/**
 * Exception thrown when a book operation is not valid.
 */
class InvalidBookOperationException extends BibliotecaException {
    public InvalidBookOperationException(String message) {
        super(message);
    }
    
    public InvalidBookOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Exception thrown when book validation fails.
 */
class BookValidationException extends BibliotecaException {
    public BookValidationException(String message) {
        super(message);
    }
    
    public BookValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}