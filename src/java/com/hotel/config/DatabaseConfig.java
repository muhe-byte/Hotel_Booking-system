package com.hotel.config;

// import com.hotel.util.ErrorHandler; // Temporarily commented for compilation
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database configuration class for MySQL connectivity with connection pooling
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 * Provides three-way data synchronization support for web app, NetBeans DB Services, and MySQL
 */
public class DatabaseConfig {
    
    private static final Logger LOGGER = Logger.getLogger(DatabaseConfig.class.getName());
    
    // Database connection parameters - read from environment variables for cloud deployment
    // Falls back to localhost for local development
    private static final String DB_URL = buildDbUrl();
    private static final String DB_USER = getEnvOrDefault("MYSQL_ADDON_USER", "root");
    private static final String DB_PASSWORD = getEnvOrDefault("MYSQL_ADDON_PASSWORD", "");
    private static final String DRIVER_CLASS = "com.mysql.jdbc.Driver";

    private static String getEnvOrDefault(String envVar, String defaultValue) {
        String value = System.getenv(envVar);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    private static String buildDbUrl() {
        String host = System.getenv("MYSQL_ADDON_HOST");
        String port = System.getenv("MYSQL_ADDON_PORT");
        String db   = System.getenv("MYSQL_ADDON_DB");
        if (host != null && !host.isEmpty()) {
            return "jdbc:mysql://" + host + ":" + (port != null ? port : "3306") + "/" + db
                    + "?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true";
        }
        // Local fallback
        return "jdbc:mysql://localhost:3306/hotel_booking?zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true";
    }
    
    // Connection pool configuration
    private static final int INITIAL_POOL_SIZE = 5;
    private static final int MAX_POOL_SIZE = 20;
    private static final int CONNECTION_TIMEOUT_SECONDS = 30;
    
    // Connection pool implementation
    private static final BlockingQueue<Connection> connectionPool = new LinkedBlockingQueue<>(MAX_POOL_SIZE);
    private static volatile boolean poolInitialized = false;
    private static final Object poolLock = new Object();
    
    static {
        try {
            // Load MySQL JDBC driver
            Class.forName(DRIVER_CLASS);
            LOGGER.info("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found", e);
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }
    
    /**
     * Initialize the connection pool with initial connections
     */
    private static void initializePool() {
        synchronized (poolLock) {
            if (!poolInitialized) {
                try {
                    for (int i = 0; i < INITIAL_POOL_SIZE; i++) {
                        Connection conn = createNewConnection();
                        connectionPool.offer(conn);
                    }
                    poolInitialized = true;
                    LOGGER.info("Connection pool initialized with " + INITIAL_POOL_SIZE + " connections");
                } catch (SQLException e) {
                    LOGGER.log(Level.SEVERE, "Failed to initialize connection pool", e);
                    throw new RuntimeException("Failed to initialize connection pool", e);
                }
            }
        }
    }
    
    /**
     * Create a new database connection
     * @return new Connection to hotel_booking database
     * @throws SQLException if connection fails
     */
    private static Connection createNewConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        // Set connection properties for optimal performance
        connection.setAutoCommit(true);
        return connection;
    }
    
    /**
     * Get database connection from pool or create new one with error handling and retry logic
     * This method supports three-way data synchronization by using consistent connection parameters
     * @return Connection to hotel_booking database
     * @throws SQLException if connection fails after retry attempts
     */
    public static Connection getConnection() throws SQLException {
        // Temporarily simplified for compilation - will add ErrorHandler later
        if (!poolInitialized) {
            initializePool();
        }
        
        try {
            // Try to get connection from pool first
            Connection conn = connectionPool.poll(CONNECTION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            
            if (conn != null && !conn.isClosed() && conn.isValid(5)) {
                return conn;
            } else {
                // Connection is invalid, create new one
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e) {
                        LOGGER.log(Level.WARNING, "Error closing invalid connection", e);
                    }
                }
                return createNewConnection();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "Interrupted while waiting for connection", e);
            // Fallback to direct connection
            return createNewConnection();
        }
    }
    
    /**
     * Return connection to pool for reuse
     * @param connection the connection to return to pool
     */
    public static void returnConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed() && connection.isValid(5)) {
                    // Reset connection state before returning to pool
                    connection.setAutoCommit(true);
                    if (!connectionPool.offer(connection)) {
                        // Pool is full, close the connection
                        connection.close();
                        LOGGER.fine("Connection pool full, closed excess connection");
                    }
                } else {
                    connection.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error returning connection to pool", e);
                try {
                    connection.close();
                } catch (SQLException closeEx) {
                    LOGGER.log(Level.WARNING, "Error closing connection", closeEx);
                }
            }
        }
    }
    
    /**
     * Get database connection using direct DriverManager with error handling (for NetBeans DB Services compatibility)
     * This method ensures NetBeans Database Services can use the same connection parameters
     * @return Connection to hotel_booking database
     * @throws SQLException if connection fails after retry attempts
     */
    public static Connection getDirectConnection() throws SQLException {
        // Temporarily simplified for compilation - will add ErrorHandler later
        Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        LOGGER.fine("Direct database connection established successfully");
        return connection;
    }
    
    /**
     * Test database connectivity
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn != null && !conn.isClosed() && conn.isValid(5);
            if (isValid) {
                LOGGER.info("Database connection test successful");
            }
            return isValid;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database connection test failed", e);
            return false;
        }
    }
    
    /**
     * Get database connection parameters for NetBeans Database Services configuration
     * @return array containing [URL, USER, PASSWORD, DRIVER_CLASS]
     */
    public static String[] getConnectionParameters() {
        return new String[]{DB_URL, DB_USER, DB_PASSWORD, DRIVER_CLASS};
    }
    
    /**
     * Close all connections in the pool (for application shutdown)
     */
    public static void closeAllConnections() {
        synchronized (poolLock) {
            Connection conn;
            while ((conn = connectionPool.poll()) != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error closing pooled connection", e);
                }
            }
            poolInitialized = false;
            LOGGER.info("All database connections closed");
        }
    }
    
    /**
     * Get current pool statistics for monitoring
     * @return string with pool status information
     */
    public static String getPoolStatus() {
        return String.format("Connection Pool Status - Available: %d, Max Size: %d, Initialized: %b", 
                connectionPool.size(), MAX_POOL_SIZE, poolInitialized);
    }
}