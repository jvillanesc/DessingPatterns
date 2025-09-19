package com.bp.biblioteca.strategy.search;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.TipoLibro;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy for searching books by type and other combined criteria.
 * 
 * This class demonstrates a more complex search strategy that can combine
 * multiple criteria. It shows how the Strategy pattern can be extended
 * to handle more sophisticated search requirements.
 */
@Component
public class SearchByTypeAndAuthor implements SearchStrategy {
    
    @Override
    public List<Libro> search(List<Libro> libros, String searchTerm) {
        if (!isValidSearchTerm(searchTerm)) {
            return List.of();
        }
        
        // This implementation searches by author but filters by type if specified
        String normalizedSearchTerm = normalizeSearchTerm(searchTerm);
        
        return libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .filter(libro -> normalizeSearchTerm(libro.getAutor()).contains(normalizedSearchTerm))
                .collect(Collectors.toList());
    }
    
    @Override
    public String getStrategyName() {
        return "Búsqueda por Tipo y Autor";
    }
    
    /**
     * Searches for books by author within a specific type.
     * 
     * @param libros The list of books to search
     * @param autor The author to search for
     * @param tipo The type of book to filter by
     * @return List of books matching both author and type criteria
     */
    public List<Libro> searchByAuthorAndType(List<Libro> libros, String autor, TipoLibro tipo) {
        if (!isValidSearchTerm(autor) || tipo == null) {
            return List.of();
        }
        
        String normalizedAutor = normalizeSearchTerm(autor);
        
        return libros.stream()
                .filter(libro -> libro.getTipo() == tipo)
                .filter(libro -> libro.getAutor() != null)
                .filter(libro -> normalizeSearchTerm(libro.getAutor()).contains(normalizedAutor))
                .collect(Collectors.toList());
    }
    
    /**
     * Searches for books by title within a specific type.
     * 
     * @param libros The list of books to search
     * @param titulo The title to search for
     * @param tipo The type of book to filter by
     * @return List of books matching both title and type criteria
     */
    public List<Libro> searchByTitleAndType(List<Libro> libros, String titulo, TipoLibro tipo) {
        if (!isValidSearchTerm(titulo) || tipo == null) {
            return List.of();
        }
        
        String normalizedTitulo = normalizeSearchTerm(titulo);
        
        return libros.stream()
                .filter(libro -> libro.getTipo() == tipo)
                .filter(libro -> libro.getTitulo() != null)
                .filter(libro -> normalizeSearchTerm(libro.getTitulo()).contains(normalizedTitulo))
                .collect(Collectors.toList());
    }
    
    /**
     * Normalizes the search term for consistent matching.
     * 
     * @param term The term to normalize
     * @return The normalized term
     */
    private String normalizeSearchTerm(String term) {
        return term.toLowerCase().trim();
    }
}