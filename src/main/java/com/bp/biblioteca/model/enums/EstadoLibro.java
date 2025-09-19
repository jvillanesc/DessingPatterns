package com.bp.biblioteca.model.enums;

/**
 * Enum representing the current state of a book in the library.
 * Used in Observer and Decorator patterns for state management.
 */
public enum EstadoLibro {
    DISPONIBLE("Disponible"),
    PRESTADO("Prestado"),
    RESERVADO("Reservado"),
    EN_MANTENIMIENTO("En Mantenimiento");
    
    private final String descripcion;
    
    EstadoLibro(String descripcion) {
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