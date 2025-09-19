package com.bp.biblioteca.model;

import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;
import com.bp.biblioteca.model.interfaces.ILibro;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core domain entity representing a Book in the library system.
 * 
 * This class demonstrates several SOLID principles:
 * - Single Responsibility: Manages only book-related data and behavior
 * - Open/Closed: Open for extension (via inheritance), closed for modification
 * - Liskov Substitution: Can be substituted wherever ILibro is expected
 * - Interface Segregation: Implements only relevant methods from ILibro
 * - Dependency Inversion: Depends on abstractions (enums) rather than concrete types
 * 
 * Used as the product in Factory patterns and base component in Decorator pattern.
 */
@Entity
@Table(name = "libros")
public class Libro implements ILibro {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "El título no puede estar vacío")
    @Column(nullable = false, length = 200)
    private String titulo;
    
    @NotBlank(message = "El autor no puede estar vacío")
    @Column(nullable = false, length = 100)
    private String autor;
    
    @NotNull(message = "El tipo de libro es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoLibro tipo;
    
    @NotNull(message = "El formato de libro es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormatoLibro formato;
    
    @NotNull(message = "El estado del libro es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoLibro estado;
    
    @Column(length = 500)
    private String descripcion;
    
    @Column(length = 20)
    private String isbn;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
    
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
    
    // Default constructor for JPA
    protected Libro() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    // Constructor for use without Builder (internal use)
    public Libro(String titulo, String autor, TipoLibro tipo, FormatoLibro formato) {
        this();
        this.titulo = titulo;
        this.autor = autor;
        this.tipo = tipo;
        this.formato = formato;
        this.estado = EstadoLibro.DISPONIBLE; // Default state
    }
    
    // Constructor for Builder pattern
    public Libro(String titulo, String autor, TipoLibro tipo, FormatoLibro formato, 
                 EstadoLibro estado, String descripcion, String isbn) {
        this(titulo, autor, tipo, formato);
        this.estado = estado != null ? estado : EstadoLibro.DISPONIBLE;
        this.descripcion = descripcion;
        this.isbn = isbn;
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    // Getters and Setters
    @Override
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    @Override
    public String getTitulo() {
        return titulo;
    }
    
    public void setTitulo(String titulo) {
        this.titulo = titulo;
        onUpdate();
    }
    
    @Override
    public String getAutor() {
        return autor;
    }
    
    public void setAutor(String autor) {
        this.autor = autor;
        onUpdate();
    }
    
    @Override
    public TipoLibro getTipo() {
        return tipo;
    }
    
    public void setTipo(TipoLibro tipo) {
        this.tipo = tipo;
        onUpdate();
    }
    
    @Override
    public FormatoLibro getFormato() {
        return formato;
    }
    
    public void setFormato(FormatoLibro formato) {
        this.formato = formato;
        onUpdate();
    }
    
    @Override
    public EstadoLibro getEstado() {
        return estado;
    }
    
    @Override
    public void setEstado(EstadoLibro estado) {
        this.estado = estado;
        onUpdate();
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
        onUpdate();
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
        onUpdate();
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
    
    // Business methods
    @Override
    public boolean isDisponible() {
        return estado == EstadoLibro.DISPONIBLE;
    }
    
    @Override
    public void prestar() {
        if (!isDisponible()) {
            throw new IllegalStateException("El libro no está disponible para préstamo");
        }
        setEstado(EstadoLibro.PRESTADO);
    }
    
    @Override
    public void devolver() {
        if (estado != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("El libro no está prestado");
        }
        setEstado(EstadoLibro.DISPONIBLE);
    }
    
    @Override
    public String getDetalles() {
        return String.format("ID: %d | %s por %s | %s - %s | Estado: %s%s",
            id != null ? id : 0,
            titulo,
            autor,
            tipo.getDescripcion(),
            formato.getDescripcion(),
            estado.getDescripcion(),
            isbn != null ? " | ISBN: " + isbn : ""
        );
    }
    
    @Override
    public String getResumen() {
        return String.format("%s - %s (%s)", titulo, autor, estado.getDescripcion());
    }
    
    // Utility methods for Clean Code
    public boolean esDelMismoTipo(Libro otro) {
        return otro != null && this.tipo == otro.tipo;
    }
    
    public boolean esDelMismoFormato(Libro otro) {
        return otro != null && this.formato == otro.formato;
    }
    
    public boolean esDelMismoAutor(Libro otro) {
        return otro != null && Objects.equals(this.autor, otro.autor);
    }
    
    // Object methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Libro libro = (Libro) o;
        return Objects.equals(id, libro.id) ||
               (Objects.equals(titulo, libro.titulo) &&
                Objects.equals(autor, libro.autor) &&
                Objects.equals(isbn, libro.isbn));
    }
    
    @Override
    public int hashCode() {
        if (id != null) {
            return Objects.hash(id);
        }
        return Objects.hash(titulo, autor, isbn);
    }
    
    @Override
    public String toString() {
        return String.format("Libro{id=%d, titulo='%s', autor='%s', tipo=%s, formato=%s, estado=%s}",
            id, titulo, autor, tipo, formato, estado);
    }
}