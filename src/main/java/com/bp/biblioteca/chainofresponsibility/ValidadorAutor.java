package com.bp.biblioteca.chainofresponsibility;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Concrete validator for book author validation.
 * 
 * This class demonstrates the Chain of Responsibility pattern by
 * implementing specific validation logic for book authors. It validates:
 * - Author is not null or empty
 * - Author name format is appropriate
 * - Author name length is within acceptable limits
 * - Author name contains valid characters
 */
@Component
public class ValidadorAutor extends Validador {
    
    private static final int MIN_AUTHOR_LENGTH = 2;
    private static final int MAX_AUTHOR_LENGTH = 100;
    
    // Pattern for valid author names (letters, spaces, dots, hyphens, apostrophes)
    private static final Pattern AUTHOR_PATTERN = Pattern.compile("^[a-zA-Z\\u00C0-\\u017F\\s.\\-']+$");
    
    @Override
    protected void performValidation(Libro libro, List<String> errors) {
        String autor = libro.getAutor();
        
        // Check if author is null or empty
        if (autor == null || autor.trim().isEmpty()) {
            errors.add("El autor del libro es obligatorio y no puede estar vacío");
            return; // No need to continue validation if author is null/empty
        }
        
        // Trim the author for further validation
        autor = autor.trim();
        
        // Check minimum length
        if (autor.length() < MIN_AUTHOR_LENGTH) {
            errors.add(String.format("El nombre del autor debe tener al menos %d caracteres", MIN_AUTHOR_LENGTH));
        }
        
        // Check maximum length
        if (autor.length() > MAX_AUTHOR_LENGTH) {
            errors.add(String.format("El nombre del autor no puede exceder %d caracteres (actual: %d)", 
                                   MAX_AUTHOR_LENGTH, autor.length()));
        }
        
        // Check if author name matches the valid pattern
        if (!AUTHOR_PATTERN.matcher(autor).matches()) {
            errors.add("El nombre del autor contiene caracteres no válidos. " +
                      "Solo se permiten letras, espacios, puntos, guiones y apostrofes");
        }
        
        // Check for suspicious patterns
        if (hasSuspiciousPatterns(autor)) {
            errors.add("El nombre del autor tiene un formato sospechoso o inválido");
        }
        
        // Check for multiple consecutive spaces or special characters
        if (hasInvalidSpacing(autor)) {
            errors.add("El nombre del autor tiene espaciado incorrecto");
        }
        
        // Validate that it's not just special characters
        if (isOnlySpecialCharacters(autor)) {
            errors.add("El nombre del autor debe contener al menos una letra");
        }
    }
    
    @Override
    public String getValidatorName() {
        return "ValidadorAutor";
    }
    
    @Override
    public boolean canHandle(String validationType) {
        return "author".equalsIgnoreCase(validationType) || "all".equalsIgnoreCase(validationType);
    }
    
    @Override
    public int getPriority() {
        return 20; // Medium-high priority - basic field validation
    }
    
    /**
     * Checks for suspicious patterns in the author name.
     * 
     * @param autor The author name to check
     * @return true if suspicious patterns are found
     */
    private boolean hasSuspiciousPatterns(String autor) {
        // Check for too many consecutive identical characters
        if (autor.matches(".*([a-zA-Z])\\1{4,}.*")) {
            return true; // More than 4 consecutive identical letters
        }
        
        // Check for patterns that look like keyboard mashing
        String[] suspiciousPatterns = {
            "qwerty", "asdf", "zxcv", "123", "abc", "xyz"
        };
        
        String lowerAutor = autor.toLowerCase();
        for (String pattern : suspiciousPatterns) {
            if (lowerAutor.contains(pattern)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Checks for invalid spacing in the author name.
     * 
     * @param autor The author name to check
     * @return true if invalid spacing is found
     */
    private boolean hasInvalidSpacing(String autor) {
        // Check for multiple consecutive spaces
        if (autor.contains("  ")) {
            return true;
        }
        
        // Check for leading or trailing dots/hyphens
        if (autor.startsWith(".") || autor.startsWith("-") || 
            autor.endsWith(".") || autor.endsWith("-")) {
            return true;
        }
        
        // Check for multiple consecutive special characters
        if (autor.matches(".*[.-]{2,}.*")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Checks if the author name consists only of special characters and spaces.
     * 
     * @param autor The author name to check
     * @return true if it contains only special characters
     */
    private boolean isOnlySpecialCharacters(String autor) {
        return autor.matches("^[\\s.'\\-]+$");
    }
    
    /**
     * Validates if an author name format is acceptable for the library system.
     * 
     * @param autor The author name to validate
     * @return true if the author name format is valid
     */
    public boolean isValidAuthorFormat(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            return false;
        }
        
        String trimmedAutor = autor.trim();
        return trimmedAutor.length() >= MIN_AUTHOR_LENGTH && 
               trimmedAutor.length() <= MAX_AUTHOR_LENGTH &&
               AUTHOR_PATTERN.matcher(trimmedAutor).matches() &&
               !hasSuspiciousPatterns(trimmedAutor) &&
               !hasInvalidSpacing(trimmedAutor) &&
               !isOnlySpecialCharacters(trimmedAutor);
    }
    
    /**
     * Normalizes an author name by cleaning up spacing and formatting.
     * 
     * @param autor The author name to normalize
     * @return The normalized author name
     */
    public String normalizeAuthorName(String autor) {
        if (autor == null) {
            return null;
        }
        
        // Trim and replace multiple spaces with single space
        String normalized = autor.trim().replaceAll("\\s+", " ");
        
        // Capitalize first letter of each word
        String[] words = normalized.split(" ");
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                result.append(" ");
            }
            
            String word = words[i];
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1).toLowerCase());
                }
            }
        }
        
        return result.toString();
    }
}