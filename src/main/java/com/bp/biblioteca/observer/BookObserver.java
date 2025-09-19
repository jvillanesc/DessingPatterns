package com.bp.biblioteca.observer;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;

/**
 * Observer pattern interface for receiving notifications about book state changes.
 * 
 * This interface defines the contract for observers that want to be notified
 * when books change state (e.g., from available to borrowed). It demonstrates:
 * - Observer pattern by defining the notification interface
 * - Loose coupling between subjects and observers
 * - Support for multiple types of book events
 * - Extensibility for different notification mechanisms
 */
public interface BookObserver {
    
    /**
     * Called when a book's state changes.
     * 
     * @param libro The book that changed state
     * @param estadoAnterior The previous state of the book
     * @param estadoNuevo The new state of the book
     */
    void onBookStateChanged(Libro libro, EstadoLibro estadoAnterior, EstadoLibro estadoNuevo);
    
    /**
     * Called when a book is added to the library.
     * 
     * @param libro The book that was added
     */
    void onBookAdded(Libro libro);
    
    /**
     * Called when a book is removed from the library.
     * 
     * @param libro The book that was removed
     */
    void onBookRemoved(Libro libro);
    
    /**
     * Gets the name of this observer for identification purposes.
     * 
     * @return The name of this observer
     */
    String getObserverName();
    
    /**
     * Determines if this observer is interested in the specific type of event.
     * Default implementation returns true for all events.
     * 
     * @param eventType The type of event (STATE_CHANGE, ADDED, REMOVED)
     * @return true if the observer wants to receive this type of event
     */
    default boolean isInterestedInEvent(BookEventType eventType) {
        return true;
    }
    
    /**
     * Enumeration of different types of book events.
     */
    enum BookEventType {
        STATE_CHANGE,
        ADDED,
        REMOVED
    }
}