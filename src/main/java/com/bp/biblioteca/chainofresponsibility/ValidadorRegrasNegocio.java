package com.bp.biblioteca.chainofresponsibility;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Concrete validator for book business rules validation.
 * 
 * This class demonstrates the Chain of Responsibility pattern by
 * implementing business logic validation for books. It validates:
 * - Combination of type and format is valid
 * - Book state is appropriate for its configuration
 * - Business rules are followed (e.g., certain books can't be in certain states)
 */
@Component
public class ValidadorRegrasNegocio extends Validador {
    
    @Override
    protected void performValidation(Libro libro, List<String> errors) {
        // Validate type and format combination
        validateTypeFormatCombination(libro, errors);
        
        // Validate state business rules
        validateStateBusinessRules(libro, errors);
        
        // Validate ISBN if present
        validateISBN(libro, errors);
        
        // Validate description appropriateness
        validateDescriptionRules(libro, errors);
    }
    
    @Override
    public String getValidatorName() {
        return "ValidadorRegrasNegocio";
    }
    
    @Override
    public boolean canHandle(String validationType) {
        return "business".equalsIgnoreCase(validationType) || "all".equalsIgnoreCase(validationType);
    }
    
    @Override
    public int getPriority() {
        return 50; // Medium priority - business rules validation
    }
    
    /**
     * Validates that the type and format combination makes sense.
     * 
     * @param libro The book to validate
     * @param errors The list to add errors to
     */
    private void validateTypeFormatCombination(Libro libro, List<String> errors) {
        // All combinations are currently valid, but this could be extended
        // For example, certain types might not be available in certain formats
        
        if (libro.getTipo() == null) {
            errors.add("El tipo de libro debe estar especificado");
        }
        
        if (libro.getFormato() == null) {
            errors.add("El formato de libro debe estar especificado");
        }
    }
    
    /**
     * Validates business rules related to book state.
     * 
     * @param libro The book to validate
     * @param errors The list to add errors to
     */
    private void validateStateBusinessRules(Libro libro, List<String> errors) {
        if (libro.getEstado() == null) {
            errors.add("El estado del libro debe estar especificado");
            return;
        }
        
        // Example business rule: Books in maintenance shouldn't be new additions
        // This is just an example - in reality, these rules would depend on business requirements
        
        switch (libro.getEstado()) {
            case PRESTADO:
                // A book marked as loaned should have proper loan tracking
                // This would typically be validated in conjunction with loan decorators
                break;
                
            case EN_MANTENIMIENTO:
                // Books in maintenance might have specific requirements
                if (libro.getDescripcion() != null && 
                    !libro.getDescripcion().toLowerCase().contains("mantenimiento")) {
                    // This is a soft warning rather than an error
                    // In a real system, you might want separate warning vs error lists
                }
                break;
                
            case RESERVADO:
                // Reserved books should not be new additions without proper reservation system
                break;
                
            case DISPONIBLE:
            default:
                // Available state is generally always valid
                break;
        }
    }
    
    /**
     * Validates ISBN format if present.
     * 
     * @param libro The book to validate
     * @param errors The list to add errors to
     */
    private void validateISBN(Libro libro, List<String> errors) {
        if (libro.getIsbn() != null && !libro.getIsbn().trim().isEmpty()) {
            String isbn = libro.getIsbn().trim().replaceAll("[\\s-]", "");
            
            // Basic ISBN validation (ISBN-10 or ISBN-13)
            if (!isValidISBN(isbn)) {
                errors.add("El formato del ISBN no es válido. Debe ser ISBN-10 o ISBN-13");
            }
        }
    }
    
    /**
     * Validates description business rules.
     * 
     * @param libro The book to validate
     * @param errors The list to add errors to
     */
    private void validateDescriptionRules(Libro libro, List<String> errors) {
        String descripcion = libro.getDescripcion();
        
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            // Check for extremely long descriptions
            if (descripcion.length() > 1000) {
                errors.add("La descripción del libro es demasiado larga (máximo 1000 caracteres)");
            }
            
            // Check for descriptions that are too short to be meaningful
            if (descripcion.trim().length() < 10) {
                errors.add("La descripción del libro debería ser más descriptiva (mínimo 10 caracteres)");
            }
        }
    }
    
    /**
     * Validates ISBN format (basic validation).
     * 
     * @param isbn The ISBN to validate (should be clean - no spaces or hyphens)
     * @return true if the ISBN format is valid
     */
    private boolean isValidISBN(String isbn) {
        if (isbn == null) {
            return false;
        }
        
        // ISBN-10: 10 digits, last one can be X
        if (isbn.length() == 10) {
            return isbn.matches("^\\d{9}[\\dX]$");
        }
        
        // ISBN-13: 13 digits
        if (isbn.length() == 13) {
            return isbn.matches("^\\d{13}$");
        }
        
        return false;
    }
    
    /**
     * Performs a comprehensive business validation check.
     * 
     * @param libro The book to validate
     * @return true if all business rules are satisfied
     */
    public boolean satisfiesBusinessRules(Libro libro) {
        List<String> errors = List.of();
        performValidation(libro, (List<String>) errors);
        return errors.isEmpty();
    }
    
    /**
     * Gets specific business rule recommendations for a book.
     * 
     * @param libro The book to analyze
     * @return A list of recommendations for improvement
     */
    public List<String> getBusinessRecommendations(Libro libro) {
        List<String> recommendations = List.of();
        
        // Add recommendations based on book properties
        if (libro.getDescripcion() == null || libro.getDescripcion().trim().isEmpty()) {
            ((List<String>) recommendations).add("Considere agregar una descripción para mejorar la información del libro");
        }
        
        if (libro.getIsbn() == null || libro.getIsbn().trim().isEmpty()) {
            ((List<String>) recommendations).add("Considere agregar un ISBN para mejor identificación del libro");
        }
        
        return recommendations;
    }
}