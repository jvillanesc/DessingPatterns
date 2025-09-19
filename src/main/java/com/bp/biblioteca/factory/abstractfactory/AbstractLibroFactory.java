package com.bp.biblioteca.factory.abstractfactory;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;

/**
 * Abstract Factory pattern implementation for creating families of related books.
 * 
 * This interface defines the contract for creating different types of books
 * within a specific format family (Physical or Digital). It demonstrates:
 * - Creation of families of related objects (books of same format)
 * - Abstract interface for product families
 * - Consistency among products of the same family
 * 
 * The Abstract Factory pattern ensures that products from the same family
 * are used together and provides consistency in book format handling.
 */
public interface AbstractLibroFactory {
    
    /**
     * Creates a fiction book in the specific format family.
     * 
     * @param titulo The title of the fiction book
     * @param autor The author of the fiction book
     * @return A fiction Libro in the appropriate format
     */
    Libro createFiccionLibro(String titulo, String autor);
    
    /**
     * Creates a non-fiction book in the specific format family.
     * 
     * @param titulo The title of the non-fiction book
     * @param autor The author of the non-fiction book
     * @return A non-fiction Libro in the appropriate format
     */
    Libro createNoFiccionLibro(String titulo, String autor);
    
    /**
     * Creates a reference book in the specific format family.
     * 
     * @param titulo The title of the reference book
     * @param autor The author of the reference book
     * @return A reference Libro in the appropriate format
     */
    Libro createReferenciaLibro(String titulo, String autor);
    
    /**
     * Gets the format family that this factory produces.
     * 
     * @return The FormatoLibro that this factory specializes in
     */
    FormatoLibro getFormatoFamily();
    
    /**
     * Validates if the factory can create books with specific characteristics.
     * 
     * @param formato The format to validate
     * @return true if this factory can create books in the specified format
     */
    default boolean canCreate(FormatoLibro formato) {
        return getFormatoFamily() == formato;
    }
}