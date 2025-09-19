package com.bp.biblioteca.service;

import com.bp.biblioteca.builder.LibroBuilder;
import com.bp.biblioteca.chainofresponsibility.ValidationChain;
import com.bp.biblioteca.decorator.PrestamoDecorator;
import com.bp.biblioteca.exception.BibliotecaException;
import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;
import com.bp.biblioteca.model.interfaces.ILibro;
import com.bp.biblioteca.observer.BookSubject;
import com.bp.biblioteca.repository.LibroRepository;
import com.bp.biblioteca.strategy.search.SearchContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for library management operations.
 * 
 * This class demonstrates several design patterns and SOLID principles:
 * - Single Responsibility: Manages only book-related business logic
 * - Dependency Inversion: Depends on abstractions (interfaces and repositories)
 * - Open/Closed: Open for extension through strategy and observer patterns
 * - Service layer pattern: Encapsulates business logic
 * - Transaction management: Ensures data consistency
 * 
 * It integrates all the design patterns implemented in the system:
 * - Uses Observer pattern for notifications
 * - Uses Strategy pattern for search operations
 * - Uses Chain of Responsibility for validation
 * - Uses Decorator pattern for loan functionality
 * - Uses Builder pattern for book creation
 */
@Service
@Transactional
public class BibliotecaService {
    
    private static final Logger logger = LoggerFactory.getLogger(BibliotecaService.class);
    
    private final LibroRepository libroRepository;
    private final ValidationChain validationChain;
    private final SearchContext searchContext;
    private final BookSubject bookSubject;
    
    public BibliotecaService(LibroRepository libroRepository,
                           ValidationChain validationChain,
                           SearchContext searchContext,
                           BookSubject bookSubject) {
        this.libroRepository = libroRepository;
        this.validationChain = validationChain;
        this.searchContext = searchContext;
        this.bookSubject = bookSubject;
    }
    
    /**
     * Adds a new book to the library with validation.
     * Demonstrates Builder pattern usage and validation chain.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param tipo The type of the book
     * @param formato The format of the book
     * @param descripcion Optional description
     * @return The saved book
     */
    public Libro agregarLibro(String titulo, String autor, TipoLibro tipo, 
                             FormatoLibro formato, String descripcion) {
        logger.info("Agregando nuevo libro: '{}' por {}", titulo, autor);
        
        // Use Builder pattern to create the book
        Libro libro = LibroBuilder.builder()
                .titulo(titulo)
                .autor(autor)
                .tipo(tipo)
                .formato(formato)
                .descripcion(descripcion)
                .estado(EstadoLibro.DISPONIBLE)
                .build();
        
        // Use Chain of Responsibility for validation
        ValidationChain.ValidationResult validationResult = validationChain.validateBook(libro);
        if (!validationResult.isValid()) {
            logger.error("Validación falló para libro '{}': {}", titulo, validationResult.getErrors());
            throw new BibliotecaException("Error de validación: " + 
                                        String.join(", ", validationResult.getErrors()));
        }
        
        // Save the book
        Libro savedLibro = libroRepository.save(libro);
        
        // Notify observers using Observer pattern
        bookSubject.notifyBookAdded(savedLibro);
        
        logger.info("Libro agregado exitosamente con ID: {}", savedLibro.getId());
        return savedLibro;
    }
    
    /**
     * Searches for books using the Strategy pattern.
     * 
     * @param searchTerm The term to search for
     * @param searchType The type of search ("title", "autor", "combined")
     * @return List of matching books
     */
    @Transactional(readOnly = true)
    public List<Libro> buscarLibros(String searchTerm, String searchType) {
        logger.info("Buscando libros con término '{}' usando estrategia '{}'", searchTerm, searchType);
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return List.of();
        }
        
        // Get all books and use Strategy pattern for search
        List<Libro> todosLosLibros = libroRepository.findAll();
        
        try {
            // Use Strategy pattern for search
            List<Libro> resultados = searchContext.searchWithStrategy(searchType, todosLosLibros, searchTerm);
            logger.info("Búsqueda completada. Encontrados {} libros", resultados.size());
            return resultados;
        } catch (IllegalArgumentException e) {
            logger.error("Estrategia de búsqueda no válida: {}", searchType);
            throw new BibliotecaException("Estrategia de búsqueda no válida: " + searchType);
        }
    }
    
    /**
     * Lists all books in the library.
     * 
     * @return List of all books
     */
    @Transactional(readOnly = true)
    public List<Libro> listarTodosLosLibros() {
        logger.info("Listando todos los libros");
        return libroRepository.findAll();
    }
    
    /**
     * Lists only available books.
     * 
     * @return List of available books
     */
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosDisponibles() {
        logger.info("Listando libros disponibles");
        return libroRepository.findAvailableBooks();
    }
    
    /**
     * Lends a book using Decorator pattern for enhanced functionality.
     * Demonstrates Observer pattern for state change notifications.
     * 
     * @param libroId The ID of the book to lend
     * @param prestatario The name of the borrower
     * @param diasPrestamo The number of days for the loan
     * @return PrestamoDecorator with loan functionality
     */
    public PrestamoDecorator prestarLibro(Long libroId, String prestatario, int diasPrestamo) {
        logger.info("Prestando libro ID {} a {} por {} días", libroId, prestatario, diasPrestamo);
        
        // Find the book
        Libro libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new BibliotecaException("Libro no encontrado con ID: " + libroId));
        
        // Check if book is available
        if (!libro.isDisponible()) {
            throw new BibliotecaException("El libro no está disponible para préstamo");
        }
        
        // Store original state for observer notification
        EstadoLibro estadoAnterior = libro.getEstado();
        
        // Use Decorator pattern to add loan functionality
        PrestamoDecorator prestamoDecorator = new PrestamoDecorator(libro);
        prestamoDecorator.prestar(prestatario, diasPrestamo);
        
        // Save the updated state
        libroRepository.save(libro);
        
        // Notify observers using Observer pattern
        bookSubject.notifyBookStateChanged(libro, estadoAnterior, libro.getEstado());
        
        logger.info("Libro prestado exitosamente a {}", prestatario);
        return prestamoDecorator;
    }
    
    /**
     * Returns a book and removes loan functionality.
     * 
     * @param libroId The ID of the book to return
     */
    public void devolverLibro(Long libroId) {
        logger.info("Devolviendo libro ID {}", libroId);
        
        // Find the book
        Libro libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new BibliotecaException("Libro no encontrado con ID: " + libroId));
        
        // Check if book is loaned
        if (libro.getEstado() != EstadoLibro.PRESTADO) {
            throw new BibliotecaException("El libro no está prestado");
        }
        
        // Store original state for observer notification
        EstadoLibro estadoAnterior = libro.getEstado();
        
        // Return the book
        libro.devolver();
        
        // Save the updated state
        libroRepository.save(libro);
        
        // Notify observers using Observer pattern
        bookSubject.notifyBookStateChanged(libro, estadoAnterior, libro.getEstado());
        
        logger.info("Libro devuelto exitosamente");
    }
    
    /**
     * Gets a book by ID.
     * 
     * @param id The ID of the book
     * @return The book if found
     */
    @Transactional(readOnly = true)
    public Optional<Libro> obtenerLibroPorId(Long id) {
        logger.debug("Obteniendo libro con ID: {}", id);
        return libroRepository.findById(id);
    }
    
    /**
     * Updates a book's information with validation.
     * 
     * @param id The ID of the book to update
     * @param titulo New title (optional)
     * @param autor New author (optional)
     * @param descripcion New description (optional)
     * @return The updated book
     */
    public Libro actualizarLibro(Long id, String titulo, String autor, String descripcion) {
        logger.info("Actualizando libro ID {}", id);
        
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new BibliotecaException("Libro no encontrado con ID: " + id));
        
        // Update fields if provided
        if (titulo != null && !titulo.trim().isEmpty()) {
            libro.setTitulo(titulo.trim());
        }
        
        if (autor != null && !autor.trim().isEmpty()) {
            libro.setAutor(autor.trim());
        }
        
        if (descripcion != null) {
            libro.setDescripcion(descripcion.trim().isEmpty() ? null : descripcion.trim());
        }
        
        // Validate the updated book
        ValidationChain.ValidationResult validationResult = validationChain.validateBook(libro);
        if (!validationResult.isValid()) {
            logger.error("Validación falló para actualización de libro ID {}: {}", id, validationResult.getErrors());
            throw new BibliotecaException("Error de validación: " + 
                                        String.join(", ", validationResult.getErrors()));
        }
        
        // Save the updated book
        Libro updatedLibro = libroRepository.save(libro);
        
        logger.info("Libro actualizado exitosamente");
        return updatedLibro;
    }
    
    /**
     * Removes a book from the library.
     * 
     * @param id The ID of the book to remove
     */
    public void eliminarLibro(Long id) {
        logger.info("Eliminando libro ID {}", id);
        
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new BibliotecaException("Libro no encontrado con ID: " + id));
        
        // Check if book can be removed (not currently loaned)
        if (libro.getEstado() == EstadoLibro.PRESTADO) {
            throw new BibliotecaException("No se puede eliminar un libro que está prestado");
        }
        
        // Remove the book
        libroRepository.delete(libro);
        
        // Notify observers
        bookSubject.notifyBookRemoved(libro);
        
        logger.info("Libro eliminado exitosamente");
    }
    
    /**
     * Gets library statistics.
     * 
     * @return A summary of library statistics
     */
    @Transactional(readOnly = true)
    public String obtenerEstadisticas() {
        logger.debug("Generando estadísticas de la biblioteca");
        
        long totalLibros = libroRepository.count();
        long disponibles = libroRepository.countByEstado(EstadoLibro.DISPONIBLE);
        long prestados = libroRepository.countByEstado(EstadoLibro.PRESTADO);
        long reservados = libroRepository.countByEstado(EstadoLibro.RESERVADO);
        long enMantenimiento = libroRepository.countByEstado(EstadoLibro.EN_MANTENIMIENTO);
        
        return String.format("""
                === ESTADÍSTICAS DE LA BIBLIOTECA ===
                Total de libros: %d
                Disponibles: %d (%.1f%%)
                Prestados: %d (%.1f%%)
                Reservados: %d (%.1f%%)
                En mantenimiento: %d (%.1f%%)
                """,
                totalLibros,
                disponibles, totalLibros > 0 ? (disponibles * 100.0 / totalLibros) : 0,
                prestados, totalLibros > 0 ? (prestados * 100.0 / totalLibros) : 0,
                reservados, totalLibros > 0 ? (reservados * 100.0 / totalLibros) : 0,
                enMantenimiento, totalLibros > 0 ? (enMantenimiento * 100.0 / totalLibros) : 0
        );
    }
}