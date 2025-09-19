package com.bp.biblioteca.decorator;

import com.bp.biblioteca.model.interfaces.ILibro;

/**
 * Concrete Decorator that adds reservation functionality to books.
 * 
 * This decorator demonstrates the Decorator pattern by adding
 * reservation-specific behavior to book objects. It allows books
 * to be reserved when they are currently unavailable.
 */
public class ReservationDecorator extends LibroDecorator {
    
    private String reservedBy;
    private java.time.LocalDateTime reservationDate;
    private int reservationPriority;
    
    /**
     * Constructor for the reservation decorator.
     * 
     * @param libro The book to decorate with reservation functionality
     */
    public ReservationDecorator(ILibro libro) {
        super(libro);
        this.reservationPriority = 1; // Default priority
    }
    
    /**
     * Makes a reservation for this book.
     * 
     * @param userId The ID of the user making the reservation
     * @param priority The priority of the reservation (1 = highest)
     */
    public void makeReservation(String userId, int priority) {
        if (isDisponible()) {
            throw new IllegalStateException("No se puede reservar un libro disponible");
        }
        
        this.reservedBy = userId;
        this.reservationDate = java.time.LocalDateTime.now();
        this.reservationPriority = priority;
    }
    
    /**
     * Cancels the current reservation.
     */
    public void cancelReservation() {
        this.reservedBy = null;
        this.reservationDate = null;
        this.reservationPriority = 1;
    }
    
    /**
     * Checks if the book is reserved.
     * 
     * @return true if the book is reserved
     */
    public boolean isReserved() {
        return reservedBy != null;
    }
    
    @Override
    public String getDetalles() {
        String baseDetails = super.getDetalles();
        
        if (isReserved()) {
            return baseDetails + String.format(" | RESERVADO por: %s (Prioridad: %d)", 
                                              reservedBy, reservationPriority);
        }
        
        return baseDetails;
    }
    
    // Getters
    public String getReservedBy() { return reservedBy; }
    public java.time.LocalDateTime getReservationDate() { return reservationDate; }
    public int getReservationPriority() { return reservationPriority; }
}