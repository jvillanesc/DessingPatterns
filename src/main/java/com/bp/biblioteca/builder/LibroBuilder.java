package com.bp.biblioteca.builder;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;

/**
 * Builder pattern implementation for constructing Libro objects.
 * 
 * This class demonstrates the Builder pattern by:
 * - Providing a fluent interface for object construction
 * - Allowing step-by-step construction of complex objects
 * - Making the construction process independent of the object representation
 * - Providing control over the construction process
 * - Supporting method chaining for better readability
 * 
 * The Builder pattern is particularly useful when:
 * - The object has many optional parameters
 * - The construction process must allow different representations
 * - The order of construction steps matters
 */
public class LibroBuilder {
    
    // Required parameters
    private String titulo;
    private String autor;
    private TipoLibro tipo;
    private FormatoLibro formato;
    
    // Optional parameters with default values
    private EstadoLibro estado = EstadoLibro.DISPONIBLE;
    private String descripcion;
    private String isbn;
    
    /**
     * Private constructor to enforce use of static factory method.
     */
    private LibroBuilder() {}
    
    /**
     * Static factory method to start the building process.
     * 
     * @return A new LibroBuilder instance
     */
    public static LibroBuilder builder() {
        return new LibroBuilder();
    }
    
    /**
     * Sets the title of the book.
     * This is a required parameter.
     * 
     * @param titulo The title of the book
     * @return This builder instance for method chaining
     */
    public LibroBuilder titulo(String titulo) {
        this.titulo = titulo;
        return this;
    }
    
    /**
     * Sets the author of the book.
     * This is a required parameter.
     * 
     * @param autor The author of the book
     * @return This builder instance for method chaining
     */
    public LibroBuilder autor(String autor) {
        this.autor = autor;
        return this;
    }
    
    /**
     * Sets the type of the book.
     * This is a required parameter.
     * 
     * @param tipo The type of the book (FICCION or NO_FICCION)
     * @return This builder instance for method chaining
     */
    public LibroBuilder tipo(TipoLibro tipo) {
        this.tipo = tipo;
        return this;
    }
    
    /**
     * Sets the format of the book.
     * This is a required parameter.
     * 
     * @param formato The format of the book (FISICO or DIGITAL)
     * @return This builder instance for method chaining
     */
    public LibroBuilder formato(FormatoLibro formato) {
        this.formato = formato;
        return this;
    }
    
    /**
     * Sets the state of the book.
     * This is optional - defaults to DISPONIBLE.
     * 
     * @param estado The state of the book
     * @return This builder instance for method chaining
     */
    public LibroBuilder estado(EstadoLibro estado) {
        this.estado = estado;
        return this;
    }
    
    /**
     * Sets the description of the book.
     * This is optional.
     * 
     * @param descripcion The description of the book
     * @return This builder instance for method chaining
     */
    public LibroBuilder descripcion(String descripcion) {
        this.descripcion = descripcion;
        return this;
    }
    
    /**
     * Sets the ISBN of the book.
     * This is optional.
     * 
     * @param isbn The ISBN of the book
     * @return This builder instance for method chaining
     */
    public LibroBuilder isbn(String isbn) {
        this.isbn = isbn;
        return this;
    }
    
    /**
     * Convenience method to set both type and format for fiction books.
     * 
     * @param formato The format of the fiction book
     * @return This builder instance for method chaining
     */
    public LibroBuilder ficcion(FormatoLibro formato) {
        this.tipo = TipoLibro.FICCION;
        this.formato = formato;
        return this;
    }
    
    /**
     * Convenience method to set both type and format for non-fiction books.
     * 
     * @param formato The format of the non-fiction book
     * @return This builder instance for method chaining
     */
    public LibroBuilder noFiccion(FormatoLibro formato) {
        this.tipo = TipoLibro.NO_FICCION;
        this.formato = formato;
        return this;
    }
    
    /**
     * Convenience method to create a physical book.
     * 
     * @param tipo The type of the physical book
     * @return This builder instance for method chaining
     */
    public LibroBuilder fisico(TipoLibro tipo) {
        this.tipo = tipo;
        this.formato = FormatoLibro.FISICO;
        return this;
    }
    
    /**
     * Convenience method to create a digital book.
     * 
     * @param tipo The type of the digital book
     * @return This builder instance for method chaining
     */
    public LibroBuilder digital(TipoLibro tipo) {
        this.tipo = tipo;
        this.formato = FormatoLibro.DIGITAL;
        return this;
    }
    
    /**
     * Builds and returns the final Libro object.
     * Validates that all required parameters are set.
     * 
     * @return A new Libro instance with the configured parameters
     * @throws IllegalStateException if required parameters are missing
     */
    public Libro build() {
        // Validate required parameters
        validateRequiredParameters();
        
        // Create and return the Libro instance
        return new Libro(titulo, autor, tipo, formato, estado, descripcion, isbn);
    }
    
    /**
     * Validates that all required parameters are set.
     * 
     * @throws IllegalStateException if any required parameter is missing
     */
    private void validateRequiredParameters() {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalStateException("El título es obligatorio");
        }
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalStateException("El autor es obligatorio");
        }
        if (tipo == null) {
            throw new IllegalStateException("El tipo de libro es obligatorio");
        }
        if (formato == null) {
            throw new IllegalStateException("El formato de libro es obligatorio");
        }
    }
    
    /**
     * Creates a copy builder from an existing Libro.
     * Useful for creating variations of existing books.
     * 
     * @param libro The libro to copy
     * @return A new LibroBuilder with the same parameters as the input libro
     */
    public static LibroBuilder fromLibro(Libro libro) {
        return LibroBuilder.builder()
                .titulo(libro.getTitulo())
                .autor(libro.getAutor())
                .tipo(libro.getTipo())
                .formato(libro.getFormato())
                .estado(libro.getEstado())
                .descripcion(libro.getDescripcion())
                .isbn(libro.getIsbn());
    }
    
    /**
     * Returns a string representation of the current builder state.
     * Useful for debugging and logging.
     * 
     * @return String representation of the builder
     */
    @Override
    public String toString() {
        return String.format("LibroBuilder{titulo='%s', autor='%s', tipo=%s, formato=%s, estado=%s}",
                titulo, autor, tipo, formato, estado);
    }
}