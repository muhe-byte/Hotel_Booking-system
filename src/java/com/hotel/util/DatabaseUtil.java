package com.hotel.util;

import com.hotel.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database utility class for common database operations
 * Provides helper methods for connection management and resource cleanup
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 */
public class DatabaseUtil {
    
    private static final Logger LOGGER = Logger.getLogger(DatabaseUtil.class.getName());
    
    /**
     * Execute a query and return the result set
     * Note: Caller is responsible for closing the connection and result set
     * @param sql the SQL query to execute
     * @param params parameters for the prepared statement
     * @return ResultSet containing query results
     * @throws SQLException if query execution fails
     */
    public static ResultSet executeQuery(String sql, Object... params) throws SQLException {
        Connection conn = DatabaseConfig.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        
        // Set parameters
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        
        return stmt.executeQuery();
    }
    
    /**
     * Execute an update statement (INSERT, UPDATE, DELETE)
     * @param sql the SQL statement to execute
     * @param params parameters for the prepared statement
     * @return number of affected rows
     * @throws SQLException if statement execution fails
     */
    public static int executeUpdate(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(sql);
            
            // Set parameters
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            
            int result = stmt.executeUpdate();
            LOGGER.fine("Executed update: " + sql + " - Affected rows: " + result);
            return result;
            
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    /**
     * Execute an update and return generated keys
     * @param sql the SQL statement to execute
     * @param params parameters for the prepared statement
     * @return ResultSet containing generated keys
     * @throws SQLException if statement execution fails
     */
    public static ResultSet executeUpdateWithKeys(String sql, Object... params) throws SQLException {
        Connection conn = DatabaseConfig.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        
        // Set parameters
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        
        stmt.executeUpdate();
        return stmt.getGeneratedKeys();
    }
    
    /**
     * Close database resources safely
     * @param conn connection to close
     * @param stmt statement to close
     * @param rs result set to close
     */
    public static void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing ResultSet", e);
            }
        }
        
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing Statement", e);
            }
        }
        
        if (conn != null) {
            // Return connection to pool instead of closing
            DatabaseConfig.returnConnection(conn);
        }
    }
    
    /**
     * Test if a table exists in the database
     * @param tableName name of the table to check
     * @return true if table exists, false otherwise
     */
    public static boolean tableExists(String tableName) {
        Connection conn = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            rs = conn.getMetaData().getTables(null, null, tableName, new String[]{"TABLE"});
            return rs.next();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error checking if table exists: " + tableName, e);
            return false;
        } finally {
            closeResources(conn, null, rs);
        }
    }
    
    /**
     * Test if a table exists in the database using provided connection
     * @param conn database connection to use
     * @param tableName name of the table to check
     * @return true if table exists, false otherwise
     */
    public static boolean tableExists(Connection conn, String tableName) {
        ResultSet rs = null;
        
        try {
            rs = conn.getMetaData().getTables(null, null, tableName, new String[]{"TABLE"});
            return rs.next();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error checking if table exists: " + tableName, e);
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error closing ResultSet", e);
                }
            }
        }
    }
    
    /**
     * Get the count of records in a table
     * @param tableName name of the table
     * @return number of records in the table
     * @throws SQLException if query fails
     */
    public static int getTableCount(String tableName) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) FROM " + tableName);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Test database connection
     * @return true if connection is successful, false otherwise
     */
    public static boolean testDatabaseConnection() {
        Connection conn = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            if (conn != null && !conn.isClosed()) {
                LOGGER.info("Database connection test successful");
                return true;
            }
            return false;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connection test failed", e);
            return false;
        } finally {
            if (conn != null) {
                DatabaseConfig.returnConnection(conn);
            }
        }
    }
    
    /**
     * Execute a transaction with multiple statements
     * @param statements array of SQL statements to execute in transaction
     * @return true if transaction completed successfully
     */
    public static boolean executeTransaction(String... statements) {
        Connection conn = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);
            
            for (String sql : statements) {
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.executeUpdate();
                }
            }
            
            conn.commit();
            LOGGER.info("Transaction completed successfully with " + statements.length + " statements");
            return true;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Transaction failed, rolling back", e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Error during rollback", rollbackEx);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error resetting auto-commit", e);
                }
                DatabaseConfig.returnConnection(conn);
            }
        }
    }
}