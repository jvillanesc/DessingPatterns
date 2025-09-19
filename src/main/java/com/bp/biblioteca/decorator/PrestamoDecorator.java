package com.bp.biblioteca.decorator;

import com.bp.biblioteca.model.interfaces.ILibro;
import com.bp.biblioteca.model.enums.EstadoLibro;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete Decorator that adds loan functionality to books.
 * 
 * This decorator demonstrates the Decorator pattern by:
 * - Adding loan-specific behavior to existing book objects
 * - Maintaining loan state information (loan date, due date, borrower)
 * - Enhancing the display methods with loan information
 * - Providing additional loan-related operations
 * 
 * The decorator adds functionality without modifying the original Libro class.
 */
public class PrestamoDecorator extends LibroDecorator {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    private LocalDateTime fechaPrestamo;
    private LocalDateTime fechaVencimiento;
    private String prestatario;
    private boolean tieneMulta;
    private double montoMulta;
    
    /**
     * Constructor for the loan decorator.
     * 
     * @param libro The book to decorate with loan functionality
     */
    public PrestamoDecorator(ILibro libro) {
        super(libro);
        this.tieneMulta = false;
        this.montoMulta = 0.0;
    }
    
    /**
     * Enhanced prestar method that includes loan tracking.
     * Overrides the base prestar method to add loan-specific functionality.
     */
    @Override
    public void prestar() {
        prestar("Usuario no especificado", 14); // Default 14 days loan
    }
    
    /**
     * Enhanced loan method with borrower information and loan period.
     * 
     * @param prestatario The name of the borrower
     * @param diasPrestamo The number of days for the loan
     */
    public void prestar(String prestatario, int diasPrestamo) {
        if (!isDisponible()) {
            throw new IllegalStateException("El libro no está disponible para préstamo");
        }
        
        // Call the original prestar method
        super.prestar();
        
        // Add loan-specific functionality
        this.prestatario = prestatario;
        this.fechaPrestamo = LocalDateTime.now();
        this.fechaVencimiento = fechaPrestamo.plusDays(diasPrestamo);
        this.tieneMulta = false;
        this.montoMulta = 0.0;
    }
    
    /**
     * Enhanced return method that handles loan completion.
     */
    @Override
    public void devolver() {
        if (getEstado() != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("El libro no está prestado");
        }
        
        // Calculate late fee if applicable
        if (isOverdue()) {
            calculateLateFee();
        }
        
        // Call the original devolver method
        super.devolver();
        
        // Clear loan information after return
        clearLoanInfo();
    }
    
    /**
     * Enhanced details method that includes loan information.
     */
    @Override
    public String getDetalles() {
        String baseDetails = super.getDetalles();
        
        if (getEstado() == EstadoLibro.PRESTADO && fechaPrestamo != null) {
            StringBuilder loanDetails = new StringBuilder(baseDetails);
            loanDetails.append(" | PRÉSTAMO: ");
            loanDetails.append("Prestatario: ").append(prestatario);
            loanDetails.append(", Fecha: ").append(fechaPrestamo.format(DATE_FORMATTER));
            loanDetails.append(", Vence: ").append(fechaVencimiento.format(DATE_FORMATTER));
            
            if (isOverdue()) {
                loanDetails.append(" [VENCIDO]");
            }
            
            if (tieneMulta) {
                loanDetails.append(String.format(" [MULTA: $%.2f]", montoMulta));
            }
            
            return loanDetails.toString();
        }
        
        return baseDetails;
    }
    
    /**
     * Enhanced summary method that includes loan status.
     */
    @Override
    public String getResumen() {
        String baseResumen = super.getResumen();
        
        if (getEstado() == EstadoLibro.PRESTADO && prestatario != null) {
            return baseResumen + String.format(" [Prestado a: %s]", prestatario);
        }
        
        return baseResumen;
    }
    
    // Loan-specific methods
    
    /**
     * Checks if the loan is overdue.
     * 
     * @return true if the loan is overdue, false otherwise
     */
    public boolean isOverdue() {
        return fechaVencimiento != null && LocalDateTime.now().isAfter(fechaVencimiento);
    }
    
    /**
     * Gets the number of days the loan is overdue.
     * 
     * @return The number of overdue days, or 0 if not overdue
     */
    public long getDaysOverdue() {
        if (!isOverdue()) {
            return 0;
        }
        
        return java.time.Duration.between(fechaVencimiento, LocalDateTime.now()).toDays();
    }
    
    /**
     * Extends the loan period by the specified number of days.
     * 
     * @param additionalDays The number of additional days
     */
    public void extendLoan(int additionalDays) {
        if (getEstado() != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Solo se pueden extender préstamos activos");
        }
        
        if (additionalDays <= 0) {
            throw new IllegalArgumentException("Los días adicionales deben ser positivos");
        }
        
        fechaVencimiento = fechaVencimiento.plusDays(additionalDays);
    }
    
    /**
     * Calculates the late fee based on overdue days.
     */
    private void calculateLateFee() {
        if (isOverdue()) {
            long overdueDay = getDaysOverdue();
            montoMulta = overdueDay * 1.0; // $1 per day overdue
            tieneMulta = montoMulta > 0;
        }
    }
    
    /**
     * Clears loan information after return.
     */
    private void clearLoanInfo() {
        fechaPrestamo = null;
        fechaVencimiento = null;
        prestatario = null;
        tieneMulta = false;
        montoMulta = 0.0;
    }
    
    // Getters for loan information
    
    public LocalDateTime getFechaPrestamo() {
        return fechaPrestamo;
    }
    
    public LocalDateTime getFechaVencimiento() {
        return fechaVencimiento;
    }
    
    public String getPrestatario() {
        return prestatario;
    }
    
    public boolean isTieneMulta() {
        return tieneMulta;
    }
    
    public double getMontoMulta() {
        return montoMulta;
    }
    
    /**
     * Gets detailed loan information.
     * 
     * @return A string with complete loan information
     */
    public String getLoanInfo() {
        if (getEstado() != EstadoLibro.PRESTADO || fechaPrestamo == null) {
            return "No hay información de préstamo activo";
        }
        
        StringBuilder info = new StringBuilder();
        info.append("Información de Préstamo:\n");
        info.append("- Prestatario: ").append(prestatario).append("\n");
        info.append("- Fecha de préstamo: ").append(fechaPrestamo.format(DATE_FORMATTER)).append("\n");
        info.append("- Fecha de vencimiento: ").append(fechaVencimiento.format(DATE_FORMATTER)).append("\n");
        info.append("- Estado: ").append(isOverdue() ? "VENCIDO" : "VIGENTE").append("\n");
        
        if (isOverdue()) {
            info.append("- Días de retraso: ").append(getDaysOverdue()).append("\n");
        }
        
        if (tieneMulta) {
            info.append("- Multa: $").append(String.format("%.2f", montoMulta)).append("\n");
        }
        
        return info.toString();
    }
}