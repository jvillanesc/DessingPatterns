package com.bp.biblioteca.singleton;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Singleton pattern implementation for database connection management.
 * Ensures only one instance of database connection manager exists.
 * 
 * This class demonstrates the Singleton pattern by:
 * - Private constructor to prevent external instantiation
 * - Volatile instance variable with double-checked locking
 * - Thread-safe lazy initialization
 * - Single point of access through getInstance()
 */
@Component
public final class DatabaseConnection {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    
    // Volatile ensures visibility of changes to variables across threads
    private static volatile DatabaseConnection instance;
    
    private DataSource dataSource;
    
    // Private constructor prevents external instantiation
    private DatabaseConnection() {
        logger.debug("DatabaseConnection instance created");
    }
    
    /**
     * Thread-safe singleton implementation using double-checked locking.
     * 
     * @return The single instance of DatabaseConnection
     */
    public static DatabaseConnection getInstance() {
        // First check (no locking)
        if (instance == null) {
            // Synchronize on class level
            synchronized (DatabaseConnection.class) {
                // Second check (with locking)
                if (instance == null) {
                    instance = new DatabaseConnection();
                    logger.info("DatabaseConnection singleton instance created");
                }
            }
        }
        return instance;
    }
    
    /**
     * Sets the DataSource for this connection manager.
     * This method is called by Spring's dependency injection.
     * 
     * @param dataSource The DataSource to be managed
     */
    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
        logger.debug("DataSource configured in DatabaseConnection");
    }
    
    /**
     * Gets a connection from the managed DataSource.
     * 
     * @return A database connection
     * @throws SQLException if connection cannot be obtained
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new IllegalStateException("DataSource not configured");
        }
        
        Connection connection = dataSource.getConnection();
        logger.debug("Database connection obtained");
        return connection;
    }
    
    /**
     * Safely closes a database connection.
     * 
     * @param connection The connection to close
     */
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                logger.debug("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Checks if the DataSource is configured and available.
     * 
     * @return true if DataSource is available, false otherwise
     */
    public boolean isAvailable() {
        return dataSource != null;
    }
    
    /**
     * Gets information about the current database connection.
     * 
     * @return String with connection information
     */
    public String getConnectionInfo() {
        if (dataSource == null) {
            return "DataSource not configured";
        }
        
        try (Connection conn = dataSource.getConnection()) {
            return String.format("Database: %s, URL: %s", 
                conn.getMetaData().getDatabaseProductName(),
                conn.getMetaData().getURL());
        } catch (SQLException e) {
            logger.error("Error getting connection info: {}", e.getMessage());
            return "Connection information unavailable";
        }
    }
}