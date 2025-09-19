package com.bp.biblioteca.factory.method;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;

/**
 * Abstract Factory Method pattern implementation.
 * 
 * This abstract class defines the factory method createLibro() that subclasses
 * must implement. It demonstrates the Factory Method pattern by:
 * - Defining the creation interface without specifying the concrete classes
 * - Allowing subclasses to decide which class to instantiate
 * - Promoting loose coupling between the creator and the concrete products
 * 
 * The pattern follows the Open/Closed Principle - open for extension
 * (new factory types) but closed for modification.
 */
public abstract class LibroFactory {
    
    /**
     * Factory method that subclasses must implement.
     * This method encapsulates the object creation logic.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param formato The format of the book (physical or digital)
     * @return A new Libro instance
     */
    public abstract Libro createLibro(String titulo, String autor, FormatoLibro formato);
    
    /**
     * Template method that uses the factory method.
     * This method demonstrates how the factory method is used in a larger algorithm.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param formato The format of the book
     * @param descripcion Optional description for the book
     * @return A fully configured Libro instance
     */
    public final Libro crearLibroCompleto(String titulo, String autor, 
                                          FormatoLibro formato, String descripcion) {
        // Use the factory method to create the basic book
        Libro libro = createLibro(titulo, autor, formato);
        
        // Add additional configuration
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            libro.setDescripcion(descripcion);
        }
        
        return libro;
    }
    
    /**
     * Utility method to validate book creation parameters.
     * Demonstrates the Template Method pattern as well.
     * 
     * @param titulo The title to validate
     * @param autor The author to validate
     * @throws IllegalArgumentException if validation fails
     */
    protected final void validarParametros(String titulo, String autor) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor no puede estar vacío");
        }
    }
}