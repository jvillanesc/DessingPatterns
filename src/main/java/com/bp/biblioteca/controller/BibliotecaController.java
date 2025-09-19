package com.bp.biblioteca.controller;

import com.bp.biblioteca.decorator.PrestamoDecorator;
import com.bp.biblioteca.exception.BibliotecaException;
import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;
import com.bp.biblioteca.service.BibliotecaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for library management operations.
 * 
 * This class demonstrates the MVC pattern by:
 * - Acting as the Controller layer in Spring MVC
 * - Handling HTTP requests and responses
 * - Delegating business logic to the service layer
 * - Providing proper error handling and HTTP status codes
 * - Following RESTful API conventions
 * 
 * It also demonstrates:
 * - Exception handling with proper HTTP responses
 * - Input validation
 * - Clean API design
 * - Documentation through annotations
 */
@RestController
@RequestMapping("/api/biblioteca")
@CrossOrigin(origins = "*")
public class BibliotecaController {
    
    private static final Logger logger = LoggerFactory.getLogger(BibliotecaController.class);
    
    private final BibliotecaService bibliotecaService;
    
    public BibliotecaController(BibliotecaService bibliotecaService) {
        this.bibliotecaService = bibliotecaService;
    }
    
    /**
     * Adds a new book to the library.
     * 
     * @param request The book creation request
     * @return ResponseEntity with the created book or error
     */
    @PostMapping("/libros")
    public ResponseEntity<?> agregarLibro(@Valid @RequestBody AgregarLibroRequest request) {
        try {
            logger.info("Recibida solicitud para agregar libro: {}", request.titulo);
            
            Libro libro = bibliotecaService.agregarLibro(
                request.titulo,
                request.autor,
                request.tipo,
                request.formato,
                request.descripcion
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
                true,
                "Libro agregado exitosamente",
                libro
            ));
            
        } catch (BibliotecaException e) {
            logger.error("Error al agregar libro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        } catch (Exception e) {
            logger.error("Error inesperado al agregar libro", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error interno del servidor",
                null
            ));
        }
    }
    
    /**
     * Searches for books using different strategies.
     * 
     * @param searchTerm The term to search for
     * @param searchType The type of search (title, autor, combined)
     * @return ResponseEntity with search results
     */
    @GetMapping("/libros/buscar")
    public ResponseEntity<?> buscarLibros(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "title") String searchType) {
        try {
            logger.info("Buscando libros con término '{}' y tipo '{}'", searchTerm, searchType);
            
            List<Libro> libros = bibliotecaService.buscarLibros(searchTerm, searchType);
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                String.format("Búsqueda completada. Encontrados %d libros", libros.size()),
                libros
            ));
            
        } catch (BibliotecaException e) {
            logger.error("Error en búsqueda: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }
    
    /**
     * Gets all books in the library.
     * 
     * @return ResponseEntity with all books
     */
    @GetMapping("/libros")
    public ResponseEntity<?> listarLibros() {
        try {
            logger.info("Listando todos los libros");
            List<Libro> libros = bibliotecaService.listarTodosLosLibros();
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                String.format("Se encontraron %d libros", libros.size()),
                libros
            ));
            
        } catch (Exception e) {
            logger.error("Error al listar libros", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error al obtener la lista de libros",
                null
            ));
        }
    }
    
    /**
     * Gets only available books.
     * 
     * @return ResponseEntity with available books
     */
    @GetMapping("/libros/disponibles")
    public ResponseEntity<?> listarLibrosDisponibles() {
        try {
            logger.info("Listando libros disponibles");
            List<Libro> libros = bibliotecaService.listarLibrosDisponibles();
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                String.format("Se encontraron %d libros disponibles", libros.size()),
                libros
            ));
            
        } catch (Exception e) {
            logger.error("Error al listar libros disponibles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error al obtener la lista de libros disponibles",
                null
            ));
        }
    }
    
    /**
     * Gets a specific book by ID.
     * 
     * @param id The book ID
     * @return ResponseEntity with the book or not found
     */
    @GetMapping("/libros/{id}")
    public ResponseEntity<?> obtenerLibro(@PathVariable Long id) {
        try {
            logger.info("Obteniendo libro con ID: {}", id);
            
            Optional<Libro> libro = bibliotecaService.obtenerLibroPorId(id);
            
            if (libro.isPresent()) {
                return ResponseEntity.ok(new ApiResponse<>(
                    true,
                    "Libro encontrado",
                    libro.get()
                ));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(
                    false,
                    "Libro no encontrado con ID: " + id,
                    null
                ));
            }
            
        } catch (Exception e) {
            logger.error("Error al obtener libro con ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error al obtener el libro",
                null
            ));
        }
    }
    
    /**
     * Lends a book to a borrower.
     * 
     * @param id The book ID
     * @param request The loan request
     * @return ResponseEntity with loan information
     */
    @PostMapping("/libros/{id}/prestar")
    public ResponseEntity<?> prestarLibro(@PathVariable Long id, 
                                         @Valid @RequestBody PrestarLibroRequest request) {
        try {
            logger.info("Prestando libro ID {} a {}", id, request.prestatario);
            
            PrestamoDecorator prestamo = bibliotecaService.prestarLibro(
                id, 
                request.prestatario, 
                request.diasPrestamo
            );
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Libro prestado exitosamente",
                Map.of(
                    "libro", prestamo.getWrappedLibro(),
                    "prestatario", prestamo.getPrestatario(),
                    "fechaPrestamo", prestamo.getFechaPrestamo(),
                    "fechaVencimiento", prestamo.getFechaVencimiento(),
                    "informacionPrestamo", prestamo.getLoanInfo()
                )
            ));
            
        } catch (BibliotecaException e) {
            logger.error("Error al prestar libro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        } catch (Exception e) {
            logger.error("Error inesperado al prestar libro", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error interno del servidor",
                null
            ));
        }
    }
    
    /**
     * Returns a book.
     * 
     * @param id The book ID
     * @return ResponseEntity with return confirmation
     */
    @PostMapping("/libros/{id}/devolver")
    public ResponseEntity<?> devolverLibro(@PathVariable Long id) {
        try {
            logger.info("Devolviendo libro ID {}", id);
            
            bibliotecaService.devolverLibro(id);
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Libro devuelto exitosamente",
                null
            ));
            
        } catch (BibliotecaException e) {
            logger.error("Error al devolver libro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        } catch (Exception e) {
            logger.error("Error inesperado al devolver libro", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error interno del servidor",
                null
            ));
        }
    }
    
    /**
     * Updates a book's information.
     * 
     * @param id The book ID
     * @param request The update request
     * @return ResponseEntity with updated book
     */
    @PutMapping("/libros/{id}")
    public ResponseEntity<?> actualizarLibro(@PathVariable Long id, 
                                           @Valid @RequestBody ActualizarLibroRequest request) {
        try {
            logger.info("Actualizando libro ID {}", id);
            
            Libro libro = bibliotecaService.actualizarLibro(
                id,
                request.titulo,
                request.autor,
                request.descripcion
            );
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Libro actualizado exitosamente",
                libro
            ));
            
        } catch (BibliotecaException e) {
            logger.error("Error al actualizar libro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar libro", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error interno del servidor",
                null
            ));
        }
    }
    
    /**
     * Deletes a book from the library.
     * 
     * @param id The book ID
     * @return ResponseEntity with deletion confirmation
     */
    @DeleteMapping("/libros/{id}")
    public ResponseEntity<?> eliminarLibro(@PathVariable Long id) {
        try {
            logger.info("Eliminando libro ID {}", id);
            
            bibliotecaService.eliminarLibro(id);
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Libro eliminado exitosamente",
                null
            ));
            
        } catch (BibliotecaException e) {
            logger.error("Error al eliminar libro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar libro", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error interno del servidor",
                null
            ));
        }
    }
    
    /**
     * Gets library statistics.
     * 
     * @return ResponseEntity with statistics
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<?> obtenerEstadisticas() {
        try {
            logger.info("Obteniendo estadísticas de la biblioteca");
            
            String estadisticas = bibliotecaService.obtenerEstadisticas();
            
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Estadísticas generadas exitosamente",
                estadisticas
            ));
            
        } catch (Exception e) {
            logger.error("Error al obtener estadísticas", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(
                false,
                "Error al generar estadísticas",
                null
            ));
        }
    }
    
    // Request DTOs
    public static class AgregarLibroRequest {
        public String titulo;
        public String autor;
        public TipoLibro tipo;
        public FormatoLibro formato;
        public String descripcion;
    }
    
    public static class PrestarLibroRequest {
        public String prestatario;
        public int diasPrestamo = 14; // Default 14 days
    }
    
    public static class ActualizarLibroRequest {
        public String titulo;
        public String autor;
        public String descripcion;
    }
    
    // Response DTO
    public static class ApiResponse<T> {
        public boolean success;
        public String message;
        public T data;
        
        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
    }
}