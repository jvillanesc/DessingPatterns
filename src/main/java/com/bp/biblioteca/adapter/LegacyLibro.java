package com.bp.biblioteca.adapter;

/**
 * Legacy book class representing an old system's book structure.
 * 
 * This class simulates a legacy system that has different method names
 * and data structures than our current ILibro interface. The Adapter
 * pattern will be used to integrate this legacy system into our
 * modern library management system.
 * 
 * This demonstrates a common real-world scenario where you need to
 * integrate with existing systems that have incompatible interfaces.
 */
public class LegacyLibro {
    
    private String bookTitle;
    private String authorName;
    private String category; // "Fiction" or "NonFiction"
    private String format; // "Physical" or "Electronic"
    private boolean isAvailable;
    private String description;
    private String bookId;
    
    // Legacy constructor
    public LegacyLibro(String bookTitle, String authorName, String category, String format) {
        this.bookTitle = bookTitle;
        this.authorName = authorName;
        this.category = category;
        this.format = format;
        this.isAvailable = true; // Default to available
        this.bookId = generateLegacyId();
    }
    
    /**
     * Legacy method to get book title (different naming convention).
     * 
     * @return The book title
     */
    public String getBookTitle() {
        return bookTitle;
    }
    
    /**
     * Legacy method to set book title.
     * 
     * @param bookTitle The book title
     */
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }
    
    /**
     * Legacy method to get author name (different naming convention).
     * 
     * @return The author name
     */
    public String getAuthorName() {
        return authorName;
    }
    
    /**
     * Legacy method to set author name.
     * 
     * @param authorName The author name
     */
    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }
    
    /**
     * Legacy method to get book category (different values than our enum).
     * 
     * @return The book category
     */
    public String getCategory() {
        return category;
    }
    
    /**
     * Legacy method to set book category.
     * 
     * @param category The book category
     */
    public void setCategory(String category) {
        this.category = category;
    }
    
    /**
     * Legacy method to get book format (different values than our enum).
     * 
     * @return The book format
     */
    public String getFormat() {
        return format;
    }
    
    /**
     * Legacy method to set book format.
     * 
     * @param format The book format
     */
    public void setFormat(String format) {
        this.format = format;
    }
    
    /**
     * Legacy method to check availability (different naming).
     * 
     * @return true if the book is available
     */
    public boolean getAvailabilityStatus() {
        return isAvailable;
    }
    
    /**
     * Legacy method to set availability.
     * 
     * @param available The availability status
     */
    public void setAvailabilityStatus(boolean available) {
        this.isAvailable = available;
    }
    
    /**
     * Legacy method to borrow a book (different naming).
     */
    public void borrowBook() {
        if (!isAvailable) {
            throw new RuntimeException("Book is not available for borrowing");
        }
        this.isAvailable = false;
    }
    
    /**
     * Legacy method to return a book (different naming).
     */
    public void returnBook() {
        if (isAvailable) {
            throw new RuntimeException("Book is not currently borrowed");
        }
        this.isAvailable = true;
    }
    
    /**
     * Legacy method to get book description.
     * 
     * @return The book description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Legacy method to set book description.
     * 
     * @param description The book description
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Legacy method to get book ID.
     * 
     * @return The book ID
     */
    public String getBookId() {
        return bookId;
    }
    
    /**
     * Legacy method to generate a book ID (different format).
     * 
     * @return A legacy-format book ID
     */
    private String generateLegacyId() {
        return "LEGACY_" + System.currentTimeMillis();
    }
    
    /**
     * Legacy method to get book information (different format).
     * 
     * @return Book information in legacy format
     */
    public String getBookInfo() {
        return String.format("Book: %s by %s [%s] - %s - Status: %s",
                           bookTitle, authorName, category, format,
                           isAvailable ? "Available" : "Borrowed");
    }
    
    /**
     * Legacy method to get short description.
     * 
     * @return Short book description
     */
    public String getShortInfo() {
        return String.format("%s - %s", bookTitle, authorName);
    }
    
    @Override
    public String toString() {
        return String.format("LegacyLibro{title='%s', author='%s', category='%s', format='%s', available=%s}",
                           bookTitle, authorName, category, format, isAvailable);
    }
}