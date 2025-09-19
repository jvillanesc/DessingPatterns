package com.bp.biblioteca.factory.abstractfactory;

import com.bp.biblioteca.factory.method.FiccionFactory;
import com.bp.biblioteca.factory.method.NoFiccionFactory;
import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import org.springframework.stereotype.Component;

/**
 * Concrete Abstract Factory for creating Digital books.
 * 
 * This factory creates families of digital books (fiction, non-fiction, reference)
 * ensuring all books have the DIGITAL format. It demonstrates:
 * - Concrete implementation of Abstract Factory
 * - Family consistency (all products are digital books)
 * - Different implementation from physical books
 * - Digital-specific enhancements and characteristics
 */
@Component
public class LibroDigitalFactory implements AbstractLibroFactory {
    
    private final FiccionFactory ficcionFactory;
    private final NoFiccionFactory noFiccionFactory;
    
    public LibroDigitalFactory(FiccionFactory ficcionFactory, NoFiccionFactory noFiccionFactory) {
        this.ficcionFactory = ficcionFactory;
        this.noFiccionFactory = noFiccionFactory;
    }
    
    @Override
    public Libro createFiccionLibro(String titulo, String autor) {
        Libro libro = ficcionFactory.createLibro(titulo, autor, FormatoLibro.DIGITAL);
        
        // Add digital-specific characteristics for fiction
        String descripcionDigital = libro.getDescripcion() + 
            " Formato digital con funciones interactivas, búsqueda de texto y marcadores.";
        libro.setDescripcion(descripcionDigital);
        
        return libro;
    }
    
    @Override
    public Libro createNoFiccionLibro(String titulo, String autor) {
        Libro libro = noFiccionFactory.createLibro(titulo, autor, FormatoLibro.DIGITAL);
        
        // Add digital-specific characteristics for non-fiction
        String descripcionDigital = libro.getDescripcion() + 
            " Versión digital con enlaces interactivos, gráficos dinámicos y búsqueda avanzada.";
        libro.setDescripcion(descripcionDigital);
        
        return libro;
    }
    
    @Override
    public Libro createReferenciaLibro(String titulo, String autor) {
        Libro libro = noFiccionFactory.createLibroReferencia(titulo, autor, FormatoLibro.DIGITAL);
        
        // Add digital-specific characteristics for reference
        String descripcionDigital = libro.getDescripcion() + 
            " Formato digital de referencia con índice interactivo y búsqueda instantánea.";
        libro.setDescripcion(descripcionDigital);
        
        return libro;
    }
    
    @Override
    public FormatoLibro getFormatoFamily() {
        return FormatoLibro.DIGITAL;
    }
    
    /**
     * Creates an enhanced digital book with multimedia features.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param tipoMultimedia The type of multimedia enhancement
     * @return An enhanced digital book
     */
    public Libro createLibroMultimedia(String titulo, String autor, String tipoMultimedia) {
        // Use fiction factory as base
        Libro libro = ficcionFactory.createLibro(titulo, autor, FormatoLibro.DIGITAL);
        
        String descripcionMultimedia = String.format(
            "Edición digital multimedia con %s. %s Incluye contenido interactivo y experiencia inmersiva.",
            tipoMultimedia, libro.getDescripcion()
        );
        libro.setDescripcion(descripcionMultimedia);
        
        return libro;
    }
    
    /**
     * Creates an interactive educational digital book.
     * 
     * @param titulo The title of the educational book
     * @param autor The author of the book
     * @param materia The subject matter
     * @return An interactive educational digital book
     */
    public Libro createLibroEducativoInteractivo(String titulo, String autor, String materia) {
        Libro libro = noFiccionFactory.createLibroEducativo(titulo, autor, FormatoLibro.DIGITAL, materia);
        
        String descripcionInteractiva = libro.getDescripcion() + 
            " Con ejercicios interactivos, simulaciones y evaluaciones automáticas.";
        libro.setDescripcion(descripcionInteractiva);
        
        return libro;
    }
}