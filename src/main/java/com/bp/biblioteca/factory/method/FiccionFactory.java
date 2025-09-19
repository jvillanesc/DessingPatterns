package com.bp.biblioteca.factory.method;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;
import org.springframework.stereotype.Component;

/**
 * Concrete Factory for creating Fiction books.
 * 
 * This class implements the Factory Method pattern by providing
 * a concrete implementation of the createLibro method specifically
 * for fiction books. It demonstrates:
 * - Concrete implementation of abstract factory method
 * - Specialization for a specific book type
 * - Encapsulation of fiction book creation logic
 */
@Component
public class FiccionFactory extends LibroFactory {
    
    /**
     * Creates a fiction book with the specified parameters.
     * 
     * @param titulo The title of the fiction book
     * @param autor The author of the fiction book
     * @param formato The format (physical or digital)
     * @return A new Libro instance configured as fiction
     */
    @Override
    public Libro createLibro(String titulo, String autor, FormatoLibro formato) {
        // Validate parameters using inherited method
        validarParametros(titulo, autor);
        
        // Create fiction book with specific type
        Libro libro = new Libro(titulo, autor, TipoLibro.FICCION, formato);
        
        // Add fiction-specific default description if none provided
        if (libro.getDescripcion() == null) {
            libro.setDescripcion("Obra de ficción que presenta historias imaginarias y personajes inventados.");
        }
        
        return libro;
    }
    
    /**
     * Factory method specific for creating fiction books with genre information.
     * This demonstrates method overloading in factory pattern.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param formato The format of the book
     * @param genero The fiction genre (e.g., "Ciencia Ficción", "Fantasía")
     * @return A new fiction Libro with genre information
     */
    public Libro createLibroConGenero(String titulo, String autor, 
                                      FormatoLibro formato, String genero) {
        Libro libro = createLibro(titulo, autor, formato);
        
        // Add genre-specific description
        String descripcionConGenero = String.format("Libro de ficción del género %s. %s", 
                                                   genero, libro.getDescripcion());
        libro.setDescripcion(descripcionConGenero);
        
        return libro;
    }
}