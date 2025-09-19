package com.bp.biblioteca.strategy.search;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy for searching books by author.
 * 
 * This class implements the Strategy pattern by providing a specific
 * search algorithm that matches books based on their author.
 * It demonstrates:
 * - Alternative implementation of the search strategy
 * - Case-insensitive partial matching for author names
 * - Support for searching by author's last name or full name
 */
@Component
public class SearchByAuthor implements SearchStrategy {
    
    @Override
    public List<Libro> search(List<Libro> libros, String searchTerm) {
        if (!isValidSearchTerm(searchTerm)) {
            return List.of(); // Return empty list for invalid terms
        }
        
        String normalizedSearchTerm = normalizeSearchTerm(searchTerm);
        
        return libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .filter(libro -> normalizeSearchTerm(libro.getAutor()).contains(normalizedSearchTerm))
                .collect(Collectors.toList());
    }
    
    @Override
    public String getStrategyName() {
        return "Búsqueda por Autor";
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
     * Searches for books by exact author name match.
     * 
     * @param libros The list of books to search
     * @param exactAuthor The exact author name to match
     * @return List of books with exact author match
     */
    public List<Libro> searchExactAuthor(List<Libro> libros, String exactAuthor) {
        if (!isValidSearchTerm(exactAuthor)) {
            return List.of();
        }
        
        String normalizedExactAuthor = normalizeSearchTerm(exactAuthor);
        
        return libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .filter(libro -> normalizeSearchTerm(libro.getAutor()).equals(normalizedExactAuthor))
                .collect(Collectors.toList());
    }
    
    /**
     * Searches for books by author's last name.
     * Assumes the last name is the last word in the author field.
     * 
     * @param libros The list of books to search
     * @param lastName The last name to search for
     * @return List of books matching the author's last name
     */
    public List<Libro> searchByLastName(List<Libro> libros, String lastName) {
        if (!isValidSearchTerm(lastName)) {
            return List.of();
        }
        
        String normalizedLastName = normalizeSearchTerm(lastName);
        
        return libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .filter(libro -> {
                    String[] nameParts = libro.getAutor().toLowerCase().trim().split("\\s+");
                    if (nameParts.length > 0) {
                        String bookLastName = nameParts[nameParts.length - 1];
                        return bookLastName.contains(normalizedLastName);
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Searches for books where the author name starts with the given term.
     * 
     * @param libros The list of books to search
     * @param authorPrefix The prefix to search for
     * @return List of books whose author names start with the prefix
     */
    public List<Libro> searchByAuthorPrefix(List<Libro> libros, String authorPrefix) {
        if (!isValidSearchTerm(authorPrefix)) {
            return List.of();
        }
        
        String normalizedPrefix = normalizeSearchTerm(authorPrefix);
        
        return libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .filter(libro -> normalizeSearchTerm(libro.getAutor()).startsWith(normalizedPrefix))
                .collect(Collectors.toList());
    }
}