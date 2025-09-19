package com.bp.biblioteca.factory.method;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;
import org.springframework.stereotype.Component;

/**
 * Concrete Factory for creating Non-Fiction books.
 * 
 * This class implements the Factory Method pattern by providing
 * a concrete implementation specifically for non-fiction books.
 * It demonstrates specialization and encapsulation of creation logic.
 */
@Component
public class NoFiccionFactory extends LibroFactory {
    
    /**
     * Creates a non-fiction book with the specified parameters.
     * 
     * @param titulo The title of the non-fiction book
     * @param autor The author of the non-fiction book
     * @param formato The format (physical or digital)
     * @return A new Libro instance configured as non-fiction
     */
    @Override
    public Libro createLibro(String titulo, String autor, FormatoLibro formato) {
        // Validate parameters using inherited method
        validarParametros(titulo, autor);
        
        // Create non-fiction book with specific type
        Libro libro = new Libro(titulo, autor, TipoLibro.NO_FICCION, formato);
        
        // Add non-fiction-specific default description if none provided
        if (libro.getDescripcion() == null) {
            libro.setDescripcion("Obra de no ficción basada en hechos reales, información educativa o divulgativa.");
        }
        
        return libro;
    }
    
    /**
     * Factory method specific for creating educational non-fiction books.
     * This demonstrates specialization within the factory.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param formato The format of the book
     * @param materia The subject matter (e.g., "Historia", "Ciencias")
     * @return A new non-fiction Libro with educational focus
     */
    public Libro createLibroEducativo(String titulo, String autor, 
                                      FormatoLibro formato, String materia) {
        Libro libro = createLibro(titulo, autor, formato);
        
        // Add educational-specific description
        String descripcionEducativa = String.format("Libro educativo de %s. %s", 
                                                   materia, libro.getDescripcion());
        libro.setDescripcion(descripcionEducativa);
        
        return libro;
    }
    
    /**
     * Factory method for creating reference books.
     * 
     * @param titulo The title of the reference book
     * @param autor The author of the reference book
     * @param formato The format of the book
     * @return A new reference Libro
     */
    public Libro createLibroReferencia(String titulo, String autor, FormatoLibro formato) {
        Libro libro = createLibro(titulo, autor, formato);
        
        String descripcionReferencia = "Libro de referencia para consulta. " + libro.getDescripcion();
        libro.setDescripcion(descripcionReferencia);
        
        return libro;
    }
}