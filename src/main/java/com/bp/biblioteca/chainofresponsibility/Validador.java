package com.bp.biblioteca.chainofresponsibility;

import com.bp.biblioteca.model.Libro;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for the Chain of Responsibility pattern.
 * 
 * This class demonstrates the Chain of Responsibility pattern by:
 * - Defining the interface for handling validation requests
 * - Maintaining a reference to the next handler in the chain
 * - Providing a template for the validation process
 * - Allowing handlers to be chained together dynamically
 * 
 * The pattern allows multiple objects to handle a request without
 * coupling the sender to specific receivers.
 */
public abstract class Validador {
    
    protected Validador nextValidator;
    
    /**
     * Sets the next validator in the chain.
     * 
     * @param nextValidator The next validator to call if this one passes
     * @return The next validator (for method chaining)
     */
    public Validador setNext(Validador nextValidator) {
        this.nextValidator = nextValidator;
        return nextValidator;
    }
    
    /**
     * Template method that defines the validation process.
     * This method implements the Chain of Responsibility pattern.
     * 
     * @param libro The book to validate
     * @return A list of validation errors (empty if validation passes)
     */
    public final List<String> validate(Libro libro) {
        List<String> errors = new ArrayList<>();
        
        // Perform this validator's specific validation
        performValidation(libro, errors);
        
        // If this validator passes and there's a next validator, call it
        if (errors.isEmpty() && nextValidator != null) {
            errors.addAll(nextValidator.validate(libro));
        }
        
        return errors;
    }
    
    /**
     * Abstract method that subclasses must implement to provide
     * their specific validation logic.
     * 
     * @param libro The book to validate
     * @param errors The list to add validation errors to
     */
    protected abstract void performValidation(Libro libro, List<String> errors);
    
    /**
     * Gets the name of this validator for identification purposes.
     * 
     * @return The name of this validator
     */
    public abstract String getValidatorName();
    
    /**
     * Determines if this validator can handle the given validation type.
     * Default implementation returns true (can handle all types).
     * 
     * @param validationType The type of validation requested
     * @return true if this validator can handle the validation type
     */
    public boolean canHandle(String validationType) {
        return true;
    }
    
    /**
     * Gets the priority of this validator (lower number = higher priority).
     * Used for ordering validators in the chain.
     * 
     * @return The priority value (default is 100)
     */
    public int getPriority() {
        return 100;
    }
}