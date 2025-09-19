package com.bp.biblioteca.decorator;

import com.bp.biblioteca.model.interfaces.ILibro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;

/**
 * Base Decorator class for the Decorator pattern implementation.
 * 
 * This abstract class demonstrates the Decorator pattern by:
 * - Implementing the same interface as the component being decorated
 * - Maintaining a reference to the component
 * - Delegating all operations to the wrapped component by default
 * - Allowing subclasses to override specific methods to add functionality
 * 
 * The Decorator pattern allows behavior to be added to objects dynamically
 * without altering their structure.
 */
public abstract class LibroDecorator implements ILibro {
    
    protected final ILibro libro;
    
    /**
     * Constructor that accepts the component to be decorated.
     * 
     * @param libro The libro component to decorate
     */
    protected LibroDecorator(ILibro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro a decorar no puede ser null");
        }
        this.libro = libro;
    }
    
    // Default implementations that delegate to the wrapped component
    
    @Override
    public Long getId() {
        return libro.getId();
    }
    
    @Override
    public String getTitulo() {
        return libro.getTitulo();
    }
    
    @Override
    public String getAutor() {
        return libro.getAutor();
    }
    
    @Override
    public TipoLibro getTipo() {
        return libro.getTipo();
    }
    
    @Override
    public FormatoLibro getFormato() {
        return libro.getFormato();
    }
    
    @Override
    public EstadoLibro getEstado() {
        return libro.getEstado();
    }
    
    @Override
    public void setEstado(EstadoLibro estado) {
        libro.setEstado(estado);
    }
    
    @Override
    public boolean isDisponible() {
        return libro.isDisponible();
    }
    
    @Override
    public void prestar() {
        libro.prestar();
    }
    
    @Override
    public void devolver() {
        libro.devolver();
    }
    
    @Override
    public String getDetalles() {
        return libro.getDetalles();
    }
    
    @Override
    public String getResumen() {
        return libro.getResumen();
    }
    
    /**
     * Gets the wrapped libro component.
     * Useful for accessing the original component if needed.
     * 
     * @return The wrapped libro component
     */
    public ILibro getWrappedLibro() {
        return libro;
    }
    
    /**
     * Unwraps all decorators to get the original component.
     * This method recursively unwraps nested decorators.
     * 
     * @return The original, non-decorated libro component
     */
    public ILibro getOriginalLibro() {
        ILibro current = libro;
        while (current instanceof LibroDecorator) {
            current = ((LibroDecorator) current).getWrappedLibro();
        }
        return current;
    }
}