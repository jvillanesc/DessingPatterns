package com.bp.biblioteca.observer;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Concrete Observer implementation for inventory management notifications.
 * 
 * This observer tracks book inventory statistics and availability.
 * It demonstrates how different observers can have different concerns
 * and behaviors in response to the same events.
 */
@Component
public class InventoryObserver implements BookObserver {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryObserver.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final Map<EstadoLibro, Integer> estadisticasEstado = new HashMap<>();
    private int totalLibros = 0;
    
    public InventoryObserver() {
        // Initialize statistics
        for (EstadoLibro estado : EstadoLibro.values()) {
            estadisticasEstado.put(estado, 0);
        }
    }
    
    @Override
    public void onBookStateChanged(Libro libro, EstadoLibro estadoAnterior, EstadoLibro estadoNuevo) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        
        // Update statistics
        updateStatistics(estadoAnterior, estadoNuevo);
        
        // Log inventory changes
        logger.debug("[{}] Inventario actualizado - Libro: '{}', Estado: {} -> {}", 
                    timestamp, libro.getTitulo(), estadoAnterior.getDescripcion(), estadoNuevo.getDescripcion());
        
        // Check for low availability
        checkAvailability();
    }
    
    @Override
    public void onBookAdded(Libro libro) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        totalLibros++;
        
        // Update statistics for the new book's state
        EstadoLibro estado = libro.getEstado();
        estadisticasEstado.put(estado, estadisticasEstado.get(estado) + 1);
        
        logger.info("[{}] Inventario: Libro agregado - Total: {} libros", timestamp, totalLibros);
    }
    
    @Override
    public void onBookRemoved(Libro libro) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        totalLibros--;
        
        // Update statistics for the removed book's state
        EstadoLibro estado = libro.getEstado();
        estadisticasEstado.put(estado, Math.max(0, estadisticasEstado.get(estado) - 1));
        
        logger.info("[{}] Inventario: Libro removido - Total: {} libros", timestamp, totalLibros);
    }
    
    @Override
    public String getObserverName() {
        return "InventoryObserver";
    }
    
    @Override
    public boolean isInterestedInEvent(BookEventType eventType) {
        // Interested in all events for inventory tracking
        return true;
    }
    
    /**
     * Updates the statistics when a book changes state.
     * 
     * @param estadoAnterior The previous state
     * @param estadoNuevo The new state
     */
    private void updateStatistics(EstadoLibro estadoAnterior, EstadoLibro estadoNuevo) {
        // Decrease count for previous state
        if (estadoAnterior != null) {
            estadisticasEstado.put(estadoAnterior, Math.max(0, estadisticasEstado.get(estadoAnterior) - 1));
        }
        
        // Increase count for new state
        if (estadoNuevo != null) {
            estadisticasEstado.put(estadoNuevo, estadisticasEstado.get(estadoNuevo) + 1);
        }
    }
    
    /**
     * Checks availability and logs warnings if needed.
     */
    private void checkAvailability() {
        int disponibles = estadisticasEstado.get(EstadoLibro.DISPONIBLE);
        int prestados = estadisticasEstado.get(EstadoLibro.PRESTADO);
        
        if (totalLibros > 0) {
            double porcentajeDisponible = (double) disponibles / totalLibros * 100;
            
            if (porcentajeDisponible < 20) {
                logger.warn("¡ALERTA! Solo {}% de los libros están disponibles ({} de {})", 
                           String.format("%.1f", porcentajeDisponible), disponibles, totalLibros);
            }
        }
    }
    
    /**
     * Gets the current inventory statistics.
     * 
     * @return A map with statistics for each book state
     */
    public Map<EstadoLibro, Integer> getEstadisticas() {
        return new HashMap<>(estadisticasEstado);
    }
    
    /**
     * Gets the total number of books in the library.
     * 
     * @return The total number of books
     */
    public int getTotalLibros() {
        return totalLibros;
    }
    
    /**
     * Gets the number of available books.
     * 
     * @return The number of available books
     */
    public int getLibrosDisponibles() {
        return estadisticasEstado.get(EstadoLibro.DISPONIBLE);
    }
    
    /**
     * Gets the number of loaned books.
     * 
     * @return The number of loaned books
     */
    public int getLibrosPrestados() {
        return estadisticasEstado.get(EstadoLibro.PRESTADO);
    }
    
    /**
     * Gets the availability percentage.
     * 
     * @return The percentage of books that are available
     */
    public double getPorcentajeDisponibilidad() {
        if (totalLibros == 0) return 0.0;
        return (double) getLibrosDisponibles() / totalLibros * 100;
    }
    
    /**
     * Gets a detailed inventory report.
     * 
     * @return A string with the complete inventory report
     */
    public String getInventoryReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== REPORTE DE INVENTARIO ===\n");
        report.append(String.format("Total de libros: %d\n", totalLibros));
        report.append(String.format("Disponibles: %d (%.1f%%)\n", 
                     getLibrosDisponibles(), getPorcentajeDisponibilidad()));
        report.append(String.format("Prestados: %d\n", getLibrosPrestados()));
        
        for (EstadoLibro estado : EstadoLibro.values()) {
            if (estado != EstadoLibro.DISPONIBLE && estado != EstadoLibro.PRESTADO) {
                int count = estadisticasEstado.get(estado);
                if (count > 0) {
                    report.append(String.format("%s: %d\n", estado.getDescripcion(), count));
                }
            }
        }
        
        return report.toString();
    }
}