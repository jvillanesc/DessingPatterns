package com.bp.biblioteca.observer;

import com.bp.biblioteca.model.Libro;
import com.bp.biblioteca.model.enums.EstadoLibro;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject class in the Observer pattern that manages book observers.
 * 
 * This class maintains a list of observers and notifies them when
 * book-related events occur. It demonstrates:
 * - Subject/Observable role in Observer pattern
 * - Thread-safe observer management
 * - Event filtering and selective notification
 * - Centralized notification management
 */
public class BookSubject {
    
    // Using CopyOnWriteArrayList for thread-safe operations
    private final List<BookObserver> observers = new CopyOnWriteArrayList<>();
    
    /**
     * Adds an observer to the notification list.
     * 
     * @param observer The observer to add
     */
    public void addObserver(BookObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    /**
     * Removes an observer from the notification list.
     * 
     * @param observer The observer to remove
     */
    public void removeObserver(BookObserver observer) {
        observers.remove(observer);
    }
    
    /**
     * Removes all observers from the notification list.
     */
    public void clearObservers() {
        observers.clear();
    }
    
    /**
     * Gets the current number of registered observers.
     * 
     * @return The number of observers
     */
    public int getObserverCount() {
        return observers.size();
    }
    
    /**
     * Gets a copy of the current observers list.
     * 
     * @return A list of current observers
     */
    public List<BookObserver> getObservers() {
        return new ArrayList<>(observers);
    }
    
    /**
     * Notifies all observers about a book state change.
     * 
     * @param libro The book that changed state
     * @param estadoAnterior The previous state
     * @param estadoNuevo The new state
     */
    public void notifyBookStateChanged(Libro libro, EstadoLibro estadoAnterior, EstadoLibro estadoNuevo) {
        notifyObservers(observer -> {
            if (observer.isInterestedInEvent(BookObserver.BookEventType.STATE_CHANGE)) {
                observer.onBookStateChanged(libro, estadoAnterior, estadoNuevo);
            }
        });
    }
    
    /**
     * Notifies all observers about a book being added.
     * 
     * @param libro The book that was added
     */
    public void notifyBookAdded(Libro libro) {
        notifyObservers(observer -> {
            if (observer.isInterestedInEvent(BookObserver.BookEventType.ADDED)) {
                observer.onBookAdded(libro);
            }
        });
    }
    
    /**
     * Notifies all observers about a book being removed.
     * 
     * @param libro The book that was removed
     */
    public void notifyBookRemoved(Libro libro) {
        notifyObservers(observer -> {
            if (observer.isInterestedInEvent(BookObserver.BookEventType.REMOVED)) {
                observer.onBookRemoved(libro);
            }
        });
    }
    
    /**
     * Internal method to safely notify all observers.
     * Catches and logs any exceptions to prevent one observer from affecting others.
     * 
     * @param notification The notification action to perform
     */
    private void notifyObservers(ObserverNotification notification) {
        for (BookObserver observer : observers) {
            try {
                notification.notify(observer);
            } catch (Exception e) {
                // Log the exception but continue notifying other observers
                System.err.printf("Error notifying observer %s: %s%n", 
                    observer.getObserverName(), e.getMessage());
            }
        }
    }
    
    /**
     * Functional interface for observer notifications.
     */
    @FunctionalInterface
    private interface ObserverNotification {
        void notify(BookObserver observer);
    }
}