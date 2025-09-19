package com.bp.biblioteca.model.enums;

/**
 * Enum representing the format of book publication.
 * Used in Abstract Factory pattern to create different book format families.
 */
public enum FormatoLibro {
    FISICO("Físico"),
    DIGITAL("Digital");
    
    private final String descripcion;
    
    FormatoLibro(String descripcion) {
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