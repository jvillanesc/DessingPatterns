package com.bp.biblioteca.observer;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete Observer implementation for loan-related notifications.
 * 
 * This class demonstrates the Observer pattern by providing specific
 * behavior for loan events. It logs loan activities and could be extended
 * to send notifications to users, update statistics, etc.
 */
@Component
public class PrestamoObserver implements BookObserver {
    
    private static final Logger logger = LoggerFactory.getLogger(PrestamoObserver.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private int totalPrestamos = 0;
    private int totalDevoluciones = 0;
    
    @Override
    public void onBookStateChanged(Libro libro, EstadoLibro estadoAnterior, EstadoLibro estadoNuevo) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        
        // Log the state change
        logger.info("[{}] Libro '{}' cambió de {} a {}", 
                   timestamp, libro.getTitulo(), estadoAnterior.getDescripcion(), estadoNuevo.getDescripcion());
        
        // Handle specific state transitions
        if (estadoAnterior == EstadoLibro.DISPONIBLE && estadoNuevo == EstadoLibro.PRESTADO) {
            handleLoanEvent(libro, timestamp);
        } else if (estadoAnterior == EstadoLibro.PRESTADO && estadoNuevo == EstadoLibro.DISPONIBLE) {
            handleReturnEvent(libro, timestamp);
        }
    }
    
    @Override
    public void onBookAdded(Libro libro) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        logger.info("[{}] Nuevo libro agregado: '{}' por {}", 
                   timestamp, libro.getTitulo(), libro.getAutor());
    }
    
    @Override
    public void onBookRemoved(Libro libro) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        logger.info("[{}] Libro removido: '{}' por {}", 
                   timestamp, libro.getTitulo(), libro.getAutor());
    }
    
    @Override
    public String getObserverName() {
        return "PrestamoObserver";
    }
    
    @Override
    public boolean isInterestedInEvent(BookEventType eventType) {
        // This observer is interested in all events
        return true;
    }
    
    /**
     * Handles loan events with specific logging and counting.
     * 
     * @param libro The book being loaned
     * @param timestamp The timestamp of the event
     */
    private void handleLoanEvent(Libro libro, String timestamp) {
        totalPrestamos++;
        logger.info("[{}] PRÉSTAMO #{}: '{}' por {} ha sido prestado", 
                   timestamp, totalPrestamos, libro.getTitulo(), libro.getAutor());
        
        // Could be extended to:
        // - Send email notifications
        // - Update loan statistics
        // - Generate loan receipts
        // - Update user loan history
    }
    
    /**
     * Handles return events with specific logging and counting.
     * 
     * @param libro The book being returned
     * @param timestamp The timestamp of the event
     */
    private void handleReturnEvent(Libro libro, String timestamp) {
        totalDevoluciones++;
        logger.info("[{}] DEVOLUCIÓN #{}: '{}' por {} ha sido devuelto", 
                   timestamp, totalDevoluciones, libro.getTitulo(), libro.getAutor());
        
        // Could be extended to:
        // - Calculate late fees
        // - Send return confirmations
        // - Update availability notifications
        // - Generate return receipts
    }
    
    /**
     * Gets the total number of loans processed.
     * 
     * @return The total number of loans
     */
    public int getTotalPrestamos() {
        return totalPrestamos;
    }
    
    /**
     * Gets the total number of returns processed.
     * 
     * @return The total number of returns
     */
    public int getTotalDevoluciones() {
        return totalDevoluciones;
    }
    
    /**
     * Resets the loan and return counters.
     */
    public void resetCounters() {
        totalPrestamos = 0;
        totalDevoluciones = 0;
        logger.info("Loan and return counters have been reset");
    }
    
    /**
     * Gets a summary of loan activity.
     * 
     * @return A string with loan activity summary
     */
    public String getActivitySummary() {
        return String.format("Actividad de Préstamos - Total préstamos: %d, Total devoluciones: %d, " +
                           "Libros actualmente prestados: %d", 
                           totalPrestamos, totalDevoluciones, totalPrestamos - totalDevoluciones);
    }
}