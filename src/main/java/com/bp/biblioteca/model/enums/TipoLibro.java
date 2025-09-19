package com.bp.biblioteca.model.enums;

/**
 * Enum representing the type of book content.
 * Used in Factory Method pattern to determine which factory to use.
 */
public enum TipoLibro {
    FICCION("Ficción"),
    NO_FICCION("No Ficción");
    
    private final String descripcion;
    
    TipoLibro(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    @Override
    public String toString() {
        return descripcion;
    }
}