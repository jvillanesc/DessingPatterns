package com.bp.biblioteca.demo;

import com.bp.biblioteca.adapter.LegacyLibro;
import com.bp.biblioteca.adapter.LegacyLibroAdapter;
import com.bp.biblioteca.builder.LibroBuilder;
import com.bp.biblioteca.decorator.PrestamoDecorator;
import com.bp.biblioteca.decorator.ReservationDecorator;
import com.bp.biblioteca.factory.abstractfactory.LibroDigitalFactory;
import com.bp.biblioteca.factory.abstractfactory.LibroFisicoFactory;
import com.bp.biblioteca.factory.method.FiccionFactory;
import com.bp.biblioteca.factory.method.NoFiccionFactory;
import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;
import com.bp.biblioteca.model.interfaces.ILibro;
import com.bp.biblioteca.observer.BookSubject;
import com.bp.biblioteca.observer.InventoryObserver;
import com.bp.biblioteca.observer.PrestamoObserver;
import com.bp.biblioteca.service.BibliotecaService;
import com.bp.biblioteca.singleton.DatabaseConnection;
import com.bp.biblioteca.strategy.search.SearchContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Demo class that showcases all implemented design patterns.
 * 
 * This class runs automatically when the Spring Boot application starts
 * and demonstrates the usage of all design patterns implemented in the system:
 * - Singleton
 * - Factory Method and Abstract Factory
 * - Builder
 * - Strategy
 * - Observer
 * - Decorator
 * - Chain of Responsibility
 * - Adapter
 * 
 * It also shows how these patterns work together in a real application.
 */
@Component
public class DesignPatternsDemo implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DesignPatternsDemo.class);
    
    private final BibliotecaService bibliotecaService;
    private final FiccionFactory ficcionFactory;
    private final NoFiccionFactory noFiccionFactory;
    private final LibroFisicoFactory libroFisicoFactory;
    private final LibroDigitalFactory libroDigitalFactory;
    private final SearchContext searchContext;
    private final BookSubject bookSubject;
    private final PrestamoObserver prestamoObserver;
    private final InventoryObserver inventoryObserver;
    
    public DesignPatternsDemo(BibliotecaService bibliotecaService,
                             FiccionFactory ficcionFactory,
                             NoFiccionFactory noFiccionFactory,
                             LibroFisicoFactory libroFisicoFactory,
                             LibroDigitalFactory libroDigitalFactory,
                             SearchContext searchContext,
                             BookSubject bookSubject,
                             PrestamoObserver prestamoObserver,
                             InventoryObserver inventoryObserver) {
        this.bibliotecaService = bibliotecaService;
        this.ficcionFactory = ficcionFactory;
        this.noFiccionFactory = noFiccionFactory;
        this.libroFisicoFactory = libroFisicoFactory;
        this.libroDigitalFactory = libroDigitalFactory;
        this.searchContext = searchContext;
        this.bookSubject = bookSubject;
        this.prestamoObserver = prestamoObserver;
        this.inventoryObserver = inventoryObserver;
    }
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("=".repeat(80));
        logger.info("INICIANDO DEMOSTRACIÓN DE PATRONES DE DISEÑO");
        logger.info("=".repeat(80));
        
        try {
            // 1. Singleton Pattern Demo
            demonstrateSingletonPattern();
            
            // 2. Factory Method Pattern Demo
            demonstrateFactoryMethodPattern();
            
            // 3. Abstract Factory Pattern Demo
            demonstrateAbstractFactoryPattern();
            
            // 4. Builder Pattern Demo
            demonstrateBuilderPattern();
            
            // 5. Strategy Pattern Demo
            demonstrateStrategyPattern();
            
            // 6. Observer Pattern Demo
            demonstrateObserverPattern();
            
            // 7. Decorator Pattern Demo
            demonstrateDecoratorPattern();
            
            // 8. Adapter Pattern Demo
            demonstrateAdapterPattern();
            
            // 9. Integration Demo - All patterns working together
            demonstrateIntegration();
            
            logger.info("=".repeat(80));
            logger.info("DEMOSTRACIÓN COMPLETADA EXITOSAMENTE");
            logger.info("=".repeat(80));
            
        } catch (Exception e) {
            logger.error("Error durante la demostración", e);
        }
    }
    
    private void demonstrateSingletonPattern() {
        logger.info("\\n1. PATRÓN SINGLETON - DatabaseConnection");
        logger.info("-".repeat(50));
        
        // Get singleton instances
        DatabaseConnection instance1 = DatabaseConnection.getInstance();
        DatabaseConnection instance2 = DatabaseConnection.getInstance();
        
        logger.info("Instancia 1: {}", instance1);
        logger.info("Instancia 2: {}", instance2);
        logger.info("¿Son la misma instancia? {}", instance1 == instance2);
        logger.info("Información de conexión: {}", instance1.getConnectionInfo());
    }
    
    private void demonstrateFactoryMethodPattern() {
        logger.info("\\n2. PATRÓN FACTORY METHOD - LibroFactory");
        logger.info("-".repeat(50));
        
        // Create fiction book using factory method
        Libro ficcionBook = ficcionFactory.createLibro("1984", "George Orwell", FormatoLibro.FISICO);
        logger.info("Libro de ficción creado: {}", ficcionBook.getDetalles());
        
        // Create non-fiction book using factory method
        Libro noFiccionBook = noFiccionFactory.createLibro("Sapiens", "Yuval Noah Harari", FormatoLibro.DIGITAL);
        logger.info("Libro de no ficción creado: {}", noFiccionBook.getDetalles());
        
        // Create specialized books
        Libro sciFiBook = ficcionFactory.createLibroConGenero("Dune", "Frank Herbert", FormatoLibro.FISICO, "Ciencia Ficción");
        logger.info("Libro de ciencia ficción: {}", sciFiBook.getDetalles());
    }
    
    private void demonstrateAbstractFactoryPattern() {
        logger.info("\\n3. PATRÓN ABSTRACT FACTORY - LibroFactory Families");
        logger.info("-".repeat(50));
        
        // Create physical books family
        logger.info("Creando familia de libros físicos:");
        Libro physicalFiction = libroFisicoFactory.createFiccionLibro("El Señor de los Anillos", "J.R.R. Tolkien");
        Libro physicalNonFiction = libroFisicoFactory.createNoFiccionLibro("Historia del Tiempo", "Stephen Hawking");
        
        logger.info("Ficción física: {}", physicalFiction.getDetalles());
        logger.info("No ficción física: {}", physicalNonFiction.getDetalles());
        
        // Create digital books family
        logger.info("\\nCreando familia de libros digitales:");
        Libro digitalFiction = libroDigitalFactory.createFiccionLibro("Neuromante", "William Gibson");
        Libro digitalNonFiction = libroDigitalFactory.createNoFiccionLibro("Clean Code", "Robert C. Martin");
        
        logger.info("Ficción digital: {}", digitalFiction.getDetalles());
        logger.info("No ficción digital: {}", digitalNonFiction.getDetalles());
        
        // Specialized digital book
        Libro multimediaBook = libroDigitalFactory.createLibroMultimedia("Ready Player One", "Ernest Cline", "Realidad Virtual");
        logger.info("Libro multimedia: {}", multimediaBook.getDetalles());
    }
    
    private void demonstrateBuilderPattern() {
        logger.info("\\n4. PATRÓN BUILDER - LibroBuilder");
        logger.info("-".repeat(50));
        
        // Build a complex book using builder pattern
        Libro complexBook = LibroBuilder.builder()
                .titulo("Don Quijote de la Mancha")
                .autor("Miguel de Cervantes")
                .ficcion(FormatoLibro.FISICO)
                .descripcion("Obra clásica de la literatura española")
                .isbn("978-84-376-0494-7")
                .estado(EstadoLibro.DISPONIBLE)
                .build();
        
        logger.info("Libro complejo creado: {}", complexBook.getDetalles());
        
        // Create a simple book with builder
        Libro simpleBook = LibroBuilder.builder()
                .titulo("Cien años de soledad")
                .autor("Gabriel García Márquez")
                .digital(TipoLibro.FICCION)
                .build();
        
        logger.info("Libro simple creado: {}", simpleBook.getDetalles());
        
        // Copy and modify existing book
        Libro copiedBook = LibroBuilder.fromLibro(complexBook)
                .formato(FormatoLibro.DIGITAL)
                .descripcion("Versión digital de la obra clásica")
                .build();
        
        logger.info("Libro copiado y modificado: {}", copiedBook.getDetalles());
    }
    
    private void demonstrateStrategyPattern() {
        logger.info("\\n5. PATRÓN STRATEGY - SearchContext");
        logger.info("-".repeat(50));
        
        // Add some books for searching
        bibliotecaService.agregarLibro("El Principito", "Antoine de Saint-Exupéry", 
                                     TipoLibro.FICCION, FormatoLibro.FISICO, "Cuento filosófico");
        bibliotecaService.agregarLibro("Steve Jobs", "Walter Isaacson", 
                                     TipoLibro.NO_FICCION, FormatoLibro.DIGITAL, "Biografía");
        
        // Demonstrate different search strategies
        logger.info("Búsqueda por título 'Principito':");
        List<Libro> titleResults = bibliotecaService.buscarLibros("Principito", "title");
        titleResults.forEach(libro -> logger.info("  - {}", libro.getResumen()));
        
        logger.info("\\nBúsqueda por autor 'Walter':");
        List<Libro> authorResults = bibliotecaService.buscarLibros("Walter", "autor");
        authorResults.forEach(libro -> logger.info("  - {}", libro.getResumen()));
        
        // Show current strategy
        logger.info("\\nEstrategia actual: {}", searchContext.getCurrentStrategyName());
        logger.info("Estrategias disponibles: {}", searchContext.getAvailableStrategyNames());
    }
    
    private void demonstrateObserverPattern() {
        logger.info("\\n6. PATRÓN OBSERVER - BookSubject y Observers");
        logger.info("-".repeat(50));
        
        // Add a book and observe notifications
        Libro observedBook = bibliotecaService.agregarLibro("Observado", "Autor Observer", 
                                                           TipoLibro.FICCION, FormatoLibro.FISICO, "Libro para observar");
        
        logger.info("Número de observers registrados: {}", bookSubject.getObserverCount());
        
        // Show observer information
        bookSubject.getObservers().forEach(observer -> 
            logger.info("Observer: {}", observer.getObserverName()));
        
        // Show statistics from inventory observer
        logger.info("\\nEstadísticas de inventario:");
        logger.info(inventoryObserver.getInventoryReport());
        
        logger.info("\\nActividad de préstamos:");
        logger.info(prestamoObserver.getActivitySummary());
    }
    
    private void demonstrateDecoratorPattern() {
        logger.info("\\n7. PATRÓN DECORATOR - PrestamoDecorator");
        logger.info("-".repeat(50));
        
        // Create a book for decoration
        Libro bookForLoan = bibliotecaService.agregarLibro("Libro Prestable", "Autor Prestable", 
                                                          TipoLibro.FICCION, FormatoLibro.FISICO, "Para préstamo");
        
        // Decorate with loan functionality
        PrestamoDecorator loanDecorator = new PrestamoDecorator(bookForLoan);
        
        logger.info("Libro original: {}", bookForLoan.getDetalles());
        logger.info("¿Está disponible? {}", loanDecorator.isDisponible());
        
        // Loan the book
        loanDecorator.prestar("Juan Pérez", 14);
        logger.info("\\nDespués del préstamo:");
        logger.info("Detalles con decorator: {}", loanDecorator.getDetalles());
        logger.info("Información de préstamo:\\n{}", loanDecorator.getLoanInfo());
        
        // Demonstrate multiple decorators
        ReservationDecorator reservationDecorator = new ReservationDecorator(loanDecorator);
        // Can't reserve a book that's available, so this is just to show the pattern
        logger.info("\\nDecorador de reserva aplicado (ejemplo de múltiples decoradores)");
        logger.info("Libro original obtenido del decorator: {}", loanDecorator.getOriginalLibro().getTitulo());
    }
    
    private void demonstrateAdapterPattern() {
        logger.info("\\n8. PATRÓN ADAPTER - LegacyLibroAdapter");
        logger.info("-".repeat(50));
        
        // Create a legacy book
        LegacyLibro legacyBook = new LegacyLibro("Legacy Title", "Legacy Author", "Fiction", "Physical");
        legacyBook.setDescription("This is a legacy book from old system");
        
        logger.info("Libro legacy original: {}", legacyBook.getBookInfo());
        
        // Adapt legacy book to modern interface
        LegacyLibroAdapter adapter = new LegacyLibroAdapter(legacyBook);
        
        logger.info("\\nLibro adaptado a interfaz moderna:");
        logger.info("ID: {}", adapter.getId());
        logger.info("Título: {}", adapter.getTitulo());
        logger.info("Autor: {}", adapter.getAutor());
        logger.info("Tipo: {}", adapter.getTipo());
        logger.info("Formato: {}", adapter.getFormato());
        logger.info("Detalles: {}", adapter.getDetalles());
        
        // Use adapter as ILibro
        ILibro adaptedAsInterface = adapter;
        logger.info("\\nUsando adapter como ILibro:");
        logger.info("Resumen: {}", adaptedAsInterface.getResumen());
        logger.info("¿Disponible? {}", adaptedAsInterface.isDisponible());
        
        // Show bidirectional functionality
        adapter.updateLegacyBook("Updated Title", "Updated Author", TipoLibro.NO_FICCION, FormatoLibro.DIGITAL);
        logger.info("\\nDespués de actualizar vía adapter:");
        logger.info("Legacy book actualizado: {}", legacyBook.getBookInfo());
    }
    
    private void demonstrateIntegration() {
        logger.info("\\n9. INTEGRACIÓN - Todos los patrones trabajando juntos");
        logger.info("-".repeat(50));
        
        // Create a book using multiple patterns
        logger.info("Creando libro usando múltiples patrones...");
        
        // 1. Use Abstract Factory to create base book
        Libro factoryBook = libroDigitalFactory.createFiccionLibro("Libro Integración", "Autor Integración");
        
        // 2. Use Builder to enhance it
        Libro enhancedBook = LibroBuilder.fromLibro(factoryBook)
                .descripcion("Libro que demuestra la integración de todos los patrones")
                .isbn("978-0-123456-78-9")
                .build();
        
        // 3. Add to service (uses Validation Chain and Observer)
        Libro savedBook = bibliotecaService.agregarLibro(
            enhancedBook.getTitulo(),
            enhancedBook.getAutor(),
            enhancedBook.getTipo(),
            enhancedBook.getFormato(),
            enhancedBook.getDescripcion()
        );
        
        // 4. Use Strategy to search for it
        List<Libro> foundBooks = bibliotecaService.buscarLibros("Integración", "title");
        logger.info("Libro encontrado vía Strategy: {}", foundBooks.get(0).getResumen());
        
        // 5. Use Decorator to loan it
        PrestamoDecorator loanedBook = bibliotecaService.prestarLibro(savedBook.getId(), "Usuario Demo", 30);
        logger.info("Libro prestado con Decorator: {}", loanedBook.getDetalles());
        
        // 6. Show Observer notifications in action
        logger.info("\\nEstadísticas finales:");
        logger.info(bibliotecaService.obtenerEstadisticas());
        
        // 7. Show all observers have been notified
        logger.info("\\nResumen de actividad de préstamos:");
        logger.info(prestamoObserver.getActivitySummary());
        
        // 8. Use Singleton for database connection info
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        logger.info("\\nInformación de conexión (Singleton): {}", dbConnection.getConnectionInfo());
        
        logger.info("\\n¡Todos los patrones integrados exitosamente!");
    }
}