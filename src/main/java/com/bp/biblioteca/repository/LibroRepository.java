package com.bp.biblioteca.repository;

import com.bp.biblioteca.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Libro entity.
 * 
 * This interface extends JpaRepository to provide basic CRUD operations
 * and defines custom query methods for specific search requirements.
 * It demonstrates the Repository pattern and Spring Data JPA integration.
 */
@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    
    /**
     * Finds books by title containing the specified text (case-insensitive).
     * 
     * @param titulo The title text to search for
     * @return List of books with matching titles
     */
    List<Libro> findByTituloContainingIgnoreCase(String titulo);
    
    /**
     * Finds books by author containing the specified text (case-insensitive).
     * 
     * @param autor The author text to search for
     * @return List of books with matching authors
     */
    List<Libro> findByAutorContainingIgnoreCase(String autor);
    
    /**
     * Finds books by exact title (case-insensitive).
     * 
     * @param titulo The exact title to search for
     * @return Optional containing the book if found
     */
    Optional<Libro> findByTituloIgnoreCase(String titulo);
    
    /**
     * Finds books by type.
     * 
     * @param tipo The type of books to find
     * @return List of books of the specified type
     */
    List<Libro> findByTipo(com.bp.biblioteca.model.enums.TipoLibro tipo);
    
    /**
     * Finds books by format.
     * 
     * @param formato The format of books to find
     * @return List of books in the specified format
     */
    List<Libro> findByFormato(com.bp.biblioteca.model.enums.FormatoLibro formato);
    
    /**
     * Finds books by state.
     * 
     * @param estado The state of books to find
     * @return List of books in the specified state
     */
    List<Libro> findByEstado(com.bp.biblioteca.model.enums.EstadoLibro estado);
    
    /**
     * Finds available books (estado = DISPONIBLE).
     * 
     * @return List of available books
     */
    @Query("SELECT l FROM Libro l WHERE l.estado = com.bp.biblioteca.model.enums.EstadoLibro.DISPONIBLE")
    List<Libro> findAvailableBooks();
    
    /**
     * Finds loaned books (estado = PRESTADO).
     * 
     * @return List of loaned books
     */
    @Query("SELECT l FROM Libro l WHERE l.estado = com.bp.biblioteca.model.enums.EstadoLibro.PRESTADO")
    List<Libro> findLoanedBooks();
    
    /**
     * Finds books by author and type.
     * 
     * @param autor The author to search for
     * @param tipo The type of books
     * @return List of books matching both criteria
     */
    List<Libro> findByAutorContainingIgnoreCaseAndTipo(String autor, com.bp.biblioteca.model.enums.TipoLibro tipo);
    
    /**
     * Finds books by title and type.
     * 
     * @param titulo The title to search for
     * @param tipo The type of books
     * @return List of books matching both criteria
     */
    List<Libro> findByTituloContainingIgnoreCaseAndTipo(String titulo, com.bp.biblioteca.model.enums.TipoLibro tipo);
    
    /**
     * Custom query to find books by ISBN.
     * 
     * @param isbn The ISBN to search for
     * @return Optional containing the book if found
     */
    @Query("SELECT l FROM Libro l WHERE l.isbn = :isbn")
    Optional<Libro> findByIsbn(@Param("isbn") String isbn);
    
    /**
     * Custom query to count books by state.
     * 
     * @param estado The state to count
     * @return Number of books in the specified state
     */
    @Query("SELECT COUNT(l) FROM Libro l WHERE l.estado = :estado")
    long countByEstado(@Param("estado") com.bp.biblioteca.model.enums.EstadoLibro estado);
    
    /**
     * Custom query to find books with description containing specific text.
     * 
     * @param descripcion The text to search for in descriptions
     * @return List of books with matching descriptions
     */
    @Query("SELECT l FROM Libro l WHERE l.descripcion IS NOT NULL AND LOWER(l.descripcion) LIKE LOWER(CONCAT('%', :descripcion, '%'))")
    List<Libro> findByDescripcionContaining(@Param("descripcion") String descripcion);
}