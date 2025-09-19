package com.bp.biblioteca.strategy.search;

import com.bp.biblioteca.model.Libro;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Context class for the Search Strategy pattern.
 * 
 * This class demonstrates the Strategy pattern by:
 * - Maintaining a reference to a strategy object
 * - Allowing runtime strategy switching
 * - Delegating the search operation to the current strategy
 * - Providing a unified interface for different search algorithms
 */
@Component
public class SearchContext {
    
    private SearchStrategy currentStrategy;
    private final Map<String, SearchStrategy> availableStrategies;
    
    public SearchContext(SearchByTitle searchByTitle, 
                        SearchByAuthor searchByAuthor,
                        SearchByTypeAndAuthor searchByTypeAndAuthor) {
        // Initialize available strategies
        this.availableStrategies = Map.of(
            "title", searchByTitle,
            "autor", searchByAuthor,
            "combined", searchByTypeAndAuthor
        );
        
        // Set default strategy
        this.currentStrategy = searchByTitle;
    }
    
    /**
     * Sets the search strategy to be used.
     * 
     * @param strategy The strategy to use for searching
     */
    public void setStrategy(SearchStrategy strategy) {
        if (strategy != null) {
            this.currentStrategy = strategy;
        }
    }
    
    /**
     * Sets the search strategy by name.
     * 
     * @param strategyName The name of the strategy to use
     * @throws IllegalArgumentException if the strategy name is not recognized
     */
    public void setStrategy(String strategyName) {
        SearchStrategy strategy = availableStrategies.get(strategyName.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown search strategy: " + strategyName);
        }
        this.currentStrategy = strategy;
    }
    
    /**
     * Performs a search using the current strategy.
     * 
     * @param libros The list of books to search in
     * @param searchTerm The term to search for
     * @return A list of books matching the search criteria
     */
    public List<Libro> executeSearch(List<Libro> libros, String searchTerm) {
        if (currentStrategy == null) {
            throw new IllegalStateException("No search strategy has been set");
        }
        
        return currentStrategy.search(libros, searchTerm);
    }
    
    /**
     * Gets the name of the current search strategy.
     * 
     * @return The name of the current strategy
     */
    public String getCurrentStrategyName() {
        return currentStrategy != null ? currentStrategy.getStrategyName() : "No strategy set";
    }
    
    /**
     * Gets all available search strategy names.
     * 
     * @return A list of available strategy names
     */
    public List<String> getAvailableStrategyNames() {
        return List.copyOf(availableStrategies.keySet());
    }
    
    /**
     * Checks if the current strategy is case-sensitive.
     * 
     * @return true if the current strategy is case-sensitive
     */
    public boolean isCurrentStrategyCaseSensitive() {
        return currentStrategy != null && currentStrategy.isCaseSensitive();
    }
    
    /**
     * Performs a search using a specific strategy without changing the current one.
     * 
     * @param strategyName The name of the strategy to use for this search
     * @param libros The list of books to search in
     * @param searchTerm The term to search for
     * @return A list of books matching the search criteria
     */
    public List<Libro> searchWithStrategy(String strategyName, List<Libro> libros, String searchTerm) {
        SearchStrategy strategy = availableStrategies.get(strategyName.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown search strategy: " + strategyName);
        }
        
        return strategy.search(libros, searchTerm);
    }
}