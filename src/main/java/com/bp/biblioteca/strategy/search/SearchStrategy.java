package com.bp.biblioteca.strategy.search;

import com.bp.biblioteca.model.Libro;

import java.util.List;

/**
 * Strategy pattern interface for different search algorithms.
 * 
 * This interface defines the contract for search strategies, demonstrating:
 * - Strategy pattern by defining a family of algorithms
 * - Encapsulation of search logic variations
 * - Runtime algorithm selection capability
 * - Open/Closed principle compliance
 * 
 * Different implementations can provide various search algorithms
 * (by title, author, ISBN, etc.) without changing client code.
 */
public interface SearchStrategy {
    
    /**
     * Searches for books based on the specific strategy implementation.
     * 
     * @param libros The list of books to search in
     * @param searchTerm The term to search for
     * @return A list of books matching the search criteria
     */
    List<Libro> search(List<Libro> libros, String searchTerm);
    
    /**
     * Gets the name of this search strategy.
     * Useful for logging and user interface display.
     * 
     * @return The name of the search strategy
     */
    String getStrategyName();
    
    /**
     * Determines if this strategy supports case-sensitive search.
     * 
     * @return true if the strategy is case-sensitive, false otherwise
     */
    default boolean isCaseSensitive() {
        return false;
    }
    
    /**
     * Validates if the search term is acceptable for this strategy.
     * 
     * @param searchTerm The term to validate
     * @return true if the search term is valid, false otherwise
     */
    default boolean isValidSearchTerm(String searchTerm) {
        return searchTerm != null && !searchTerm.trim().isEmpty();
    }
}