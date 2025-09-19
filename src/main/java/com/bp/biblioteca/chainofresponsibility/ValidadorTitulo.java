package com.bp.biblioteca.chainofresponsibility;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Concrete validator for book title validation.
 * 
 * This class demonstrates the Chain of Responsibility pattern by
 * implementing specific validation logic for book titles. It validates:
 * - Title is not null or empty
 * - Title meets minimum length requirements
 * - Title doesn't contain inappropriate characters
 * - Title is not excessively long
 */
@Component
public class ValidadorTitulo extends Validador {
    
    private static final int MIN_TITLE_LENGTH = 1;
    private static final int MAX_TITLE_LENGTH = 200;
    private static final String FORBIDDEN_CHARS = "<>{}[]|\\";
    
    @Override
    protected void performValidation(Libro libro, List<String> errors) {
        String titulo = libro.getTitulo();
        
        // Check if title is null or empty
        if (titulo == null || titulo.trim().isEmpty()) {
            errors.add("El título del libro es obligatorio y no puede estar vacío");
            return; // No need to continue validation if title is null/empty
        }
        
        // Trim the title for further validation
        titulo = titulo.trim();
        
        // Check minimum length
        if (titulo.length() < MIN_TITLE_LENGTH) {
            errors.add(String.format("El título debe tener al menos %d carácter(es)", MIN_TITLE_LENGTH));
        }
        
        // Check maximum length
        if (titulo.length() > MAX_TITLE_LENGTH) {
            errors.add(String.format("El título no puede exceder %d caracteres (actual: %d)", 
                                   MAX_TITLE_LENGTH, titulo.length()));
        }
        
        // Check for forbidden characters
        for (char forbiddenChar : FORBIDDEN_CHARS.toCharArray()) {
            if (titulo.indexOf(forbiddenChar) >= 0) {
                errors.add(String.format("El título contiene el carácter prohibido: '%c'", forbiddenChar));
            }
        }
        
        // Check for title that is only whitespace or special characters
        if (titulo.matches("^[\\s\\p{Punct}]*$")) {
            errors.add("El título debe contener al menos un carácter alfanumérico");
        }
        
        // Check for inappropriate content (basic check)
        if (containsInappropriateContent(titulo)) {
            errors.add("El título contiene contenido inapropiado");
        }
    }
    
    @Override
    public String getValidatorName() {
        return "ValidadorTitulo";
    }
    
    @Override
    public boolean canHandle(String validationType) {
        return "title".equalsIgnoreCase(validationType) || "all".equalsIgnoreCase(validationType);
    }
    
    @Override
    public int getPriority() {
        return 10; // High priority - basic field validation should come first
    }
    
    /**
     * Checks if the title contains inappropriate content.
     * This is a basic implementation and could be enhanced with more sophisticated filtering.
     * 
     * @param titulo The title to check
     * @return true if inappropriate content is found
     */
    private boolean containsInappropriateContent(String titulo) {
        // List of inappropriate words (this could be externalized to a configuration file)
        String[] inappropriateWords = {"test_inappropriate"}; // Minimal list for demonstration
        
        String lowerTitle = titulo.toLowerCase();
        for (String word : inappropriateWords) {
            if (lowerTitle.contains(word.toLowerCase())) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Validates if a title format is acceptable for the library system.
     * 
     * @param titulo The title to validate
     * @return true if the title format is valid
     */
    public boolean isValidTitleFormat(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return false;
        }
        
        String trimmedTitle = titulo.trim();
        return trimmedTitle.length() >= MIN_TITLE_LENGTH && 
               trimmedTitle.length() <= MAX_TITLE_LENGTH &&
               !containsForbiddenCharacters(trimmedTitle) &&
               !containsInappropriateContent(trimmedTitle);
    }
    
    /**
     * Checks if the title contains any forbidden characters.
     * 
     * @param titulo The title to check
     * @return true if forbidden characters are found
     */
    private boolean containsForbiddenCharacters(String titulo) {
        for (char forbiddenChar : FORBIDDEN_CHARS.toCharArray()) {
            if (titulo.indexOf(forbiddenChar) >= 0) {
                return true;
            }
        }
        return false;
    }
}