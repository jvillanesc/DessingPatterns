package com.bp.biblioteca.model.interfaces;

import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;

/**
 * Interface defining the contract for a Book in the library system.
 * This interface follows the Interface Segregation Principle (ISP) by providing
 * only the essential methods that all book implementations must have.
 * 
 * Used in:
 * - Adapter pattern: to adapt legacy book systems
 * - Decorator pattern: as the base component to be decorated
 * - Factory patterns: as the product interface
 */
public interface ILibro {
    
    // Core identifiers
    Long getId();
    String getTitulo();
    String getAutor();
    
    // Type and format information
    TipoLibro getTipo();
    FormatoLibro getFormato();
    
    // State management
    EstadoLibro getEstado();
    void setEstado(EstadoLibro estado);
    
    // Book operations
    boolean isDisponible();
    void prestar();
    void devolver();
    
    // Display information
    String getDetalles();
    String getResumen();
}