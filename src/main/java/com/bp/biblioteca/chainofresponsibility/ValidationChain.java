package com.bp.biblioteca.chainofresponsibility;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Context class for managing the Chain of Responsibility validation.
 * 
 * This class demonstrates how to set up and manage a chain of validators.
 * It provides:
 * - Chain construction and management
 * - Centralized validation orchestration
 * - Flexible validator ordering
 * - Comprehensive validation reporting
 */
@Component
public class ValidationChain {
    
    private final List<Validador> availableValidators;
    private Validador chainHead;
    
    /**
     * Constructor that initializes the validation chain with available validators.
     * 
     * @param validadorTitulo The title validator
     * @param validadorAutor The author validator
     * @param validadorRegrasNegocio The business rules validator
     */
    public ValidationChain(ValidadorTitulo validadorTitulo,
                          ValidadorAutor validadorAutor,
                          ValidadorRegrasNegocio validadorRegrasNegocio) {
        
        this.availableValidators = List.of(validadorTitulo, validadorAutor, validadorRegrasNegocio);
        buildDefaultChain();
    }
    
    /**
     * Builds the default validation chain ordered by priority.
     */
    private void buildDefaultChain() {
        // Sort validators by priority (lower number = higher priority)
        List<Validador> sortedValidators = new ArrayList<>(availableValidators);
        sortedValidators.sort(Comparator.comparingInt(Validador::getPriority));
        
        // Build the chain
        buildChain(sortedValidators);
    }
    
    /**
     * Builds a validation chain from a list of validators.
     * 
     * @param validators The list of validators to chain together
     */
    private void buildChain(List<Validador> validators) {
        if (validators.isEmpty()) {
            chainHead = null;
            return;
        }
        
        chainHead = validators.get(0);
        Validador current = chainHead;
        
        for (int i = 1; i < validators.size(); i++) {
            current = current.setNext(validators.get(i));
        }
    }
    
    /**
     * Validates a book using the complete validation chain.
     * 
     * @param libro The book to validate
     * @return A validation result containing all errors found
     */
    public ValidationResult validateBook(Libro libro) {
        if (libro == null) {
            return new ValidationResult(false, List.of("El libro no puede ser null"));
        }
        
        if (chainHead == null) {
            return new ValidationResult(false, List.of("No hay validadores configurados"));
        }
        
        List<String> errors = chainHead.validate(libro);
        boolean isValid = errors.isEmpty();
        
        return new ValidationResult(isValid, errors);
    }
    
    /**
     * Validates a book using only specific types of validators.
     * 
     * @param libro The book to validate
     * @param validationType The type of validation to perform
     * @return A validation result for the specific validation type
     */
    public ValidationResult validateBookWithType(Libro libro, String validationType) {
        if (libro == null) {
            return new ValidationResult(false, List.of("El libro no puede ser null"));
        }
        
        // Filter validators by type
        List<Validador> filteredValidators = availableValidators.stream()
                .filter(validator -> validator.canHandle(validationType))
                .sorted(Comparator.comparingInt(Validador::getPriority))
                .toList();
        
        if (filteredValidators.isEmpty()) {
            return new ValidationResult(false, 
                List.of("No hay validadores disponibles para el tipo: " + validationType));
        }
        
        // Build temporary chain and validate
        buildChain(filteredValidators);
        List<String> errors = chainHead.validate(libro);
        
        // Restore default chain
        buildDefaultChain();
        
        boolean isValid = errors.isEmpty();
        return new ValidationResult(isValid, errors);
    }
    
    /**
     * Gets information about all available validators.
     * 
     * @return A list of validator information
     */
    public List<String> getValidatorInfo() {
        return availableValidators.stream()
                .map(validator -> String.format("%s (Priority: %d)", 
                                               validator.getValidatorName(), 
                                               validator.getPriority()))
                .toList();
    }
    
    /**
     * Checks if the validation chain is properly configured.
     * 
     * @return true if the chain is valid
     */
    public boolean isChainValid() {
        return chainHead != null && !availableValidators.isEmpty();
    }
    
    /**
     * Validates multiple books in batch.
     * 
     * @param libros The list of books to validate
     * @return A list of validation results
     */
    public List<BatchValidationResult> validateBooks(List<Libro> libros) {
        List<BatchValidationResult> results = new ArrayList<>();
        
        for (int i = 0; i < libros.size(); i++) {
            Libro libro = libros.get(i);
            ValidationResult result = validateBook(libro);
            results.add(new BatchValidationResult(i, libro, result));
        }
        
        return results;
    }
    
    /**
     * Inner class representing the result of a validation operation.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;
        
        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = new ArrayList<>(errors);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }
        
        public int getErrorCount() {
            return errors.size();
        }
        
        public String getErrorSummary() {
            if (valid) {
                return "Validación exitosa";
            }
            
            return String.format("Validación falló con %d error(es): %s", 
                               errors.size(), String.join("; ", errors));
        }
    }
    
    /**
     * Inner class representing the result of batch validation.
     */
    public static class BatchValidationResult {
        private final int index;
        private final Libro libro;
        private final ValidationResult result;
        
        public BatchValidationResult(int index, Libro libro, ValidationResult result) {
            this.index = index;
            this.libro = libro;
            this.result = result;
        }
        
        public int getIndex() { return index; }
        public Libro getLibro() { return libro; }
        public ValidationResult getResult() { return result; }
        
        public boolean isValid() { return result.isValid(); }
        
        public String getSummary() {
            return String.format("Libro #%d (%s): %s", 
                               index + 1, 
                               libro.getTitulo(), 
                               result.getErrorSummary());
        }
    }
}