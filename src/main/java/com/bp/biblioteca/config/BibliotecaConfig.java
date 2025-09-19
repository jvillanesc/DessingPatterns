package com.bp.biblioteca.config;

import com.bp.biblioteca.observer.BookSubject;
import com.bp.biblioteca.observer.InventoryObserver;
import com.bp.biblioteca.observer.PrestamoObserver;
import com.bp.biblioteca.singleton.DatabaseConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Spring Configuration class for setting up beans and dependencies.
 * 
 * This class demonstrates:
 * - Configuration pattern in Spring
 * - Bean definition and dependency injection setup
 * - Integration of design patterns with Spring framework
 */
@Configuration
public class BibliotecaConfig {
    
    /**
     * Creates and configures the BookSubject bean for Observer pattern.
     * Sets up all observers to be notified of book events.
     * 
     * @param prestamoObserver The loan observer
     * @param inventoryObserver The inventory observer
     * @return Configured BookSubject with observers attached
     */
    @Bean
    public BookSubject bookSubject(PrestamoObserver prestamoObserver, 
                                  InventoryObserver inventoryObserver) {
        BookSubject bookSubject = new BookSubject();
        
        // Add observers to the subject
        bookSubject.addObserver(prestamoObserver);
        bookSubject.addObserver(inventoryObserver);
        
        return bookSubject;
    }
    
    /**
     * Configures the DatabaseConnection singleton with the DataSource.
     * This ensures the singleton has access to the Spring-managed DataSource.
     * 
     * @param dataSource The Spring-managed DataSource
     * @return The configured DatabaseConnection singleton
     */
    @Bean
    public DatabaseConnection databaseConnection(DataSource dataSource) {
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        dbConnection.setDataSource(dataSource);
        return dbConnection;
    }
}