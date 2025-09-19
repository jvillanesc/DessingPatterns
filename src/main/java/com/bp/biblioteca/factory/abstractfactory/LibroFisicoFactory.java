package com.bp.biblioteca.factory.abstractfactory;

import com.bp.biblioteca.factory.method.FiccionFactory;
import com.bp.biblioteca.factory.method.NoFiccionFactory;
import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Concrete Abstract Factory for creating Physical books.
 * 
 * This factory creates families of physical books (fiction, non-fiction, reference)
 * ensuring all books have the FISICO format. It demonstrates:
 * - Concrete implementation of Abstract Factory
 * - Family consistency (all products are physical books)
 * - Composition with Factory Method factories
 * - Dependency injection with Spring
 */
@Component
public class LibroFisicoFactory implements AbstractLibroFactory {
    
    private final FiccionFactory ficcionFactory;
    private final NoFiccionFactory noFiccionFactory;
    
    public LibroFisicoFactory(FiccionFactory ficcionFactory, NoFiccionFactory noFiccionFactory) {
        this.ficcionFactory = ficcionFactory;
        this.noFiccionFactory = noFiccionFactory;
    }
    
    @Override
    public Libro createFiccionLibro(String titulo, String autor) {
        Libro libro = ficcionFactory.createLibro(titulo, autor, FormatoLibro.FISICO);
        
        // Add physical-specific characteristics for fiction
        String descripcionFisica = libro.getDescripcion() + 
            " Edición física con páginas impresas en papel de alta calidad.";
        libro.setDescripcion(descripcionFisica);
        
        return libro;
    }
    
    @Override
    public Libro createNoFiccionLibro(String titulo, String autor) {
        Libro libro = noFiccionFactory.createLibro(titulo, autor, FormatoLibro.FISICO);
        
        // Add physical-specific characteristics for non-fiction
        String descripcionFisica = libro.getDescripcion() + 
            " Formato físico ideal para estudio y consulta, con índices y referencias impresas.";
        libro.setDescripcion(descripcionFisica);
        
        return libro;
    }
    
    @Override
    public Libro createReferenciaLibro(String titulo, String autor) {
        Libro libro = noFiccionFactory.createLibroReferencia(titulo, autor, FormatoLibro.FISICO);
        
        // Add physical-specific characteristics for reference
        String descripcionFisica = libro.getDescripcion() + 
            " Edición física de referencia con encuadernación resistente para uso frecuente.";
        libro.setDescripcion(descripcionFisica);
        
        return libro;
    }
    
    @Override
    public FormatoLibro getFormatoFamily() {
        return FormatoLibro.FISICO;
    }
    
    /**
     * Creates a special edition physical book with enhanced characteristics.
     * 
     * @param titulo The title of the book
     * @param autor The author of the book
     * @param tipoEspecial The type of special edition
     * @return A special edition physical book
     */
    public Libro createEdicionEspecial(String titulo, String autor, String tipoEspecial) {
        // Use fiction factory as base, but can be extended
        Libro libro = ficcionFactory.createLibro(titulo, autor, FormatoLibro.FISICO);
        
        String descripcionEspecial = String.format(
            "Edición especial %s. %s Incluye características premium como papel especial y diseño exclusivo.",
            tipoEspecial, libro.getDescripcion()
        );
        libro.setDescripcion(descripcionEspecial);
        
        return libro;
    }
}