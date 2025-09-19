package com.bp.biblioteca.strategy.search;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy for searching books by title.
 * 
 * This class implements the Strategy pattern by providing a specific
 * search algorithm that matches books based on their title.
 * It demonstrates:
 * - Concrete implementation of the search strategy
 * - Case-insensitive partial matching
 * - Stream API usage for functional programming approach
 */
@Component
public class SearchByTitle implements SearchStrategy {
    
    @Override
    public List<Libro> search(List<Libro> libros, String searchTerm) {
        if (!isValidSearchTerm(searchTerm)) {
            return List.of(); // Return empty list for invalid terms
        }
        
        String normalizedSearchTerm = normalizeSearchTerm(searchTerm);
        
        return libros.stream()
                .filter(libro -> libro.getTitulo() != null)
                .filter(libro -> normalizeSearchTerm(libro.getTitulo()).contains(normalizedSearchTerm))
                .collect(Collectors.toList());
    }
    
    @Override
    public String getStrategyName() {
        return "Búsqueda por Título";
    }
    
    @Override
    public boolean isCaseSensitive() {
        return false;
    }
    
    /**
     * Normalizes the search term for consistent matching.
     * Converts to lowercase and removes extra whitespace.
     * 
     * @param term The term to normalize
     * @return The normalized term
     */
    private String normalizeSearchTerm(String term) {
        return term.toLowerCase().trim();
    }
    
    /**
     * Performs an exact title match search.
     * Useful when you need precise matching instead of partial.
     * 
     * @param libros The list of books to search
     * @param exactTitle The exact title to match
     * @return List of books with exact title match
     */
    public List<Libro> searchExactTitle(List<Libro> libros, String exactTitle) {
        if (!isValidSearchTerm(exactTitle)) {
            return List.of();
        }
        
        String normalizedExactTitle = normalizeSearchTerm(exactTitle);
        
        return libros.stream()
                .filter(libro -> libro.getTitulo() != null)
                .filter(libro -> normalizeSearchTerm(libro.getTitulo()).equals(normalizedExactTitle))
                .collect(Collectors.toList());
    }
    
    /**
     * Searches for books where the title starts with the given term.
     * 
     * @param libros The list of books to search
     * @param titlePrefix The prefix to search for
     * @return List of books whose titles start with the prefix
     */
    public List<Libro> searchByTitlePrefix(List<Libro> libros, String titlePrefix) {
        if (!isValidSearchTerm(titlePrefix)) {
            return List.of();
        }
        
        String normalizedPrefix = normalizeSearchTerm(titlePrefix);
        
        return libros.stream()
                .filter(libro -> libro.getTitulo() != null)
                .filter(libro -> normalizeSearchTerm(libro.getTitulo()).startsWith(normalizedPrefix))
                .collect(Collectors.toList());
    }
}