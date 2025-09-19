package com.bp.biblioteca.adapter;

import com.bp.biblioteca.model.interfaces.ILibro;
import com.bp.biblioteca.model.enums.EstadoLibro;
import com.bp.biblioteca.model.enums.FormatoLibro;
import com.bp.biblioteca.model.enums.TipoLibro;

/**
 * Adapter class that makes LegacyLibro compatible with ILibro interface.
 * 
 * This class demonstrates the Adapter pattern by:
 * - Implementing the target interface (ILibro)
 * - Wrapping the adaptee class (LegacyLibro)
 * - Translating between incompatible interfaces
 * - Converting data formats and method calls
 * - Enabling integration of legacy systems with modern interfaces
 * 
 * The Adapter pattern allows classes with incompatible interfaces
 * to work together without modifying their existing code.
 */
public class LegacyLibroAdapter implements ILibro {
    
    private final LegacyLibro legacyLibro;
    
    /**
     * Constructor that wraps a LegacyLibro instance.
     * 
     * @param legacyLibro The legacy book to adapt
     */
    public LegacyLibroAdapter(LegacyLibro legacyLibro) {
        if (legacyLibro == null) {
            throw new IllegalArgumentException("Legacy libro cannot be null");
        }
        this.legacyLibro = legacyLibro;
    }
    
    @Override
    public Long getId() {
        // Convert legacy string ID to Long
        // Extract numeric part from legacy ID format "LEGACY_123456789"
        String legacyId = legacyLibro.getBookId();
        if (legacyId != null && legacyId.startsWith("LEGACY_")) {
            try {
                return Long.parseLong(legacyId.substring(7));
            } catch (NumberFormatException e) {
                // If parsing fails, return a hash-based ID
                return (long) legacyId.hashCode();
            }
        }
        return null;
    }
    
    @Override
    public String getTitulo() {
        return legacyLibro.getBookTitle();
    }
    
    @Override
    public String getAutor() {
        return legacyLibro.getAuthorName();
    }
    
    @Override
    public TipoLibro getTipo() {
        // Convert legacy category to our enum
        String category = legacyLibro.getCategory();
        if (category == null) {
            return TipoLibro.FICCION; // Default value
        }
        
        return switch (category.toLowerCase()) {
            case "fiction" -> TipoLibro.FICCION;
            case "nonfiction", "non-fiction" -> TipoLibro.NO_FICCION;
            default -> TipoLibro.FICCION; // Default for unknown types
        };
    }
    
    @Override
    public FormatoLibro getFormato() {
        // Convert legacy format to our enum
        String format = legacyLibro.getFormat();
        if (format == null) {
            return FormatoLibro.FISICO; // Default value
        }
        
        return switch (format.toLowerCase()) {
            case "physical" -> FormatoLibro.FISICO;
            case "electronic", "digital" -> FormatoLibro.DIGITAL;
            default -> FormatoLibro.FISICO; // Default for unknown formats
        };
    }
    
    @Override
    public EstadoLibro getEstado() {
        // Convert legacy availability status to our enum
        return legacyLibro.getAvailabilityStatus() ? EstadoLibro.DISPONIBLE : EstadoLibro.PRESTADO;
    }
    
    @Override
    public void setEstado(EstadoLibro estado) {
        // Convert our enum to legacy availability status
        if (estado == null) {
            return;
        }
        
        switch (estado) {
            case DISPONIBLE:
                legacyLibro.setAvailabilityStatus(true);
                break;
            case PRESTADO:
                legacyLibro.setAvailabilityStatus(false);
                break;
            case RESERVADO:
            case EN_MANTENIMIENTO:
                // Legacy system doesn't support these states, map to unavailable
                legacyLibro.setAvailabilityStatus(false);
                break;
        }
    }
    
    @Override
    public boolean isDisponible() {
        return legacyLibro.getAvailabilityStatus();
    }
    
    @Override
    public void prestar() {
        try {
            legacyLibro.borrowBook();
        } catch (RuntimeException e) {
            // Convert legacy exception to our exception format
            throw new IllegalStateException("No se puede prestar el libro: " + e.getMessage());
        }
    }
    
    @Override
    public void devolver() {
        try {
            legacyLibro.returnBook();
        } catch (RuntimeException e) {
            // Convert legacy exception to our exception format
            throw new IllegalStateException("No se puede devolver el libro: " + e.getMessage());
        }
    }
    
    @Override
    public String getDetalles() {
        // Adapt legacy getBookInfo() to our getDetalles() format
        String legacyInfo = legacyLibro.getBookInfo();
        
        // Enhance with our standard format
        Long id = getId();
        String detalles = String.format("ID: %d | %s | %s - %s | Estado: %s",
                                       id != null ? id : 0,
                                       getTitulo(),
                                       getAutor(),
                                       getTipo().getDescripcion(),
                                       getFormato().getDescripcion(),
                                       getEstado().getDescripcion());
        
        // Add legacy information as additional context
        detalles += " | [Legacy: " + legacyInfo + "]";
        
        return detalles;
    }
    
    @Override
    public String getResumen() {
        // Adapt legacy getShortInfo() to our getResumen() format
        return String.format("%s - %s (%s)", getTitulo(), getAutor(), getEstado().getDescripcion());
    }
    
    /**
     * Gets the wrapped legacy libro for direct access if needed.
     * 
     * @return The wrapped LegacyLibro instance
     */
    public LegacyLibro getLegacyLibro() {
        return legacyLibro;
    }
    
    /**
     * Checks if this adapter is wrapping a legacy book.
     * 
     * @return true (always, since this is a legacy adapter)
     */
    public boolean isLegacyBook() {
        return true;
    }
    
    /**
     * Gets the original legacy book ID.
     * 
     * @return The legacy format book ID
     */
    public String getLegacyId() {
        return legacyLibro.getBookId();
    }
    
    /**
     * Updates the legacy book with data from our modern interface.
     * This method allows bidirectional data synchronization.
     * 
     * @param titulo New title
     * @param autor New author
     * @param tipo New type
     * @param formato New format
     */
    public void updateLegacyBook(String titulo, String autor, TipoLibro tipo, FormatoLibro formato) {
        if (titulo != null) {
            legacyLibro.setBookTitle(titulo);
        }
        
        if (autor != null) {
            legacyLibro.setAuthorName(autor);
        }
        
        if (tipo != null) {
            String legacyCategory = switch (tipo) {
                case FICCION -> "Fiction";
                case NO_FICCION -> "NonFiction";
            };
            legacyLibro.setCategory(legacyCategory);
        }
        
        if (formato != null) {
            String legacyFormat = switch (formato) {
                case FISICO -> "Physical";
                case DIGITAL -> "Electronic";
            };
            legacyLibro.setFormat(legacyFormat);
        }
    }
    
    @Override
    public String toString() {
        return String.format("LegacyLibroAdapter{wrapping: %s}", legacyLibro.toString());
    }
}