package com.hotel.dao;

import com.hotel.entity.Guest;
import com.hotel.config.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Guest entity operations
 * Implements guest creation and retrieval methods
 * Provides email-based guest lookup functionality
 * Includes guest information validation
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class GuestDAO {
    
    private static final Logger LOGGER = Logger.getLogger(GuestDAO.class.getName());
    
    // SQL Queries
    private static final String INSERT_GUEST_SQL = 
        "INSERT INTO guests (first_name, last_name, email, phone, address, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?)";
    
    private static final String FIND_BY_ID_SQL = 
        "SELECT * FROM guests WHERE id = ?";
    
    private static final String FIND_BY_EMAIL_SQL = 
        "SELECT * FROM guests WHERE email = ?";
    
    private static final String FIND_BY_NAME_SQL = 
        "SELECT * FROM guests WHERE first_name = ? AND last_name = ?";
    
    private static final String FIND_BY_PHONE_SQL = 
        "SELECT * FROM guests WHERE phone = ?";
    
    private static final String FIND_ALL_SQL = 
        "SELECT * FROM guests ORDER BY last_name ASC, first_name ASC";
    
    private static final String UPDATE_GUEST_SQL = 
        "UPDATE guests SET first_name = ?, last_name = ?, email = ?, phone = ?, address = ? WHERE id = ?";
    
    private static final String DELETE_GUEST_SQL = 
        "DELETE FROM guests WHERE id = ?";
    
    private static final String COUNT_GUESTS_SQL = 
        "SELECT COUNT(*) FROM guests";
    
    private static final String SEARCH_GUESTS_SQL = 
        "SELECT * FROM guests WHERE " +
        "(first_name LIKE ? OR last_name LIKE ? OR email LIKE ?) " +
        "ORDER BY last_name ASC, first_name ASC";
    
    private static final String CHECK_EMAIL_EXISTS_SQL = 
        "SELECT COUNT(*) FROM guests WHERE email = ? AND id != ?";
    
    /**
     * Save a new guest to the database
     * 
     * @param guest the guest to save
     * @return the saved guest with generated ID
     */
    public Guest save(Guest guest) {
        if (guest == null || !guest.isValid()) {
            throw new IllegalArgumentException("Invalid guest data provided");
        }
        
        // Check if email already exists
        if (isEmailExists(guest.getEmail(), null)) {
            throw new IllegalArgumentException("Guest with email " + guest.getEmail() + " already exists");
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet generatedKeys = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(INSERT_GUEST_SQL, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setString(1, guest.getFirstName());
            stmt.setString(2, guest.getLastName());
            stmt.setString(3, guest.getEmail());
            stmt.setString(4, guest.getPhone());
            stmt.setString(5, guest.getAddress());
            stmt.setTimestamp(6, new Timestamp(guest.getCreatedAt().getTime()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating guest failed, no rows affected");
            }
            
            generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                guest.setId(generatedKeys.getLong(1));
            } else {
                throw new SQLException("Creating guest failed, no ID obtained");
            }
            
            LOGGER.info("Successfully saved guest: " + guest.getFullName() + " (" + guest.getEmail() + ")");
            return guest;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving guest: " + guest.getEmail(), e);
            throw new RuntimeException("Failed to save guest", e);
        } finally {
            closeResources(generatedKeys, stmt, conn);
        }
    }
    
    /**
     * Find guest by ID
     * 
     * @param id guest ID
     * @return Guest object or null if not found
     */
    public Guest findById(Long id) {
        if (id == null) {
            return null;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_ID_SQL);
            stmt.setLong(1, id);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Guest guest = mapResultSetToGuest(rs);
                LOGGER.fine("Found guest with ID: " + id);
                return guest;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding guest by ID: " + id, e);
            throw new RuntimeException("Failed to find guest by ID", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return null;
    }
    
    /**
     * Find guest by email address
     * This is the primary lookup method for guest identification
     * 
     * @param email the email address to search for
     * @return Guest object or null if not found
     */
    public Guest findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_EMAIL_SQL);
            stmt.setString(1, email.trim().toLowerCase());
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Guest guest = mapResultSetToGuest(rs);
                LOGGER.fine("Found guest with email: " + email);
                return guest;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding guest by email: " + email, e);
            throw new RuntimeException("Failed to find guest by email", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return null;
    }
    
    /**
     * Find guests by first and last name
     * 
     * @param firstName the first name to search for
     * @param lastName the last name to search for
     * @return list of guests with matching names
     */
    public List<Guest> findByName(String firstName, String lastName) {
        List<Guest> guests = new ArrayList<>();
        
        if (firstName == null || firstName.trim().isEmpty() || 
            lastName == null || lastName.trim().isEmpty()) {
            return guests;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_NAME_SQL);
            stmt.setString(1, firstName.trim());
            stmt.setString(2, lastName.trim());
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Guest guest = mapResultSetToGuest(rs);
                guests.add(guest);
            }
            
            LOGGER.info("Found " + guests.size() + " guests with name: " + firstName + " " + lastName);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding guests by name: " + firstName + " " + lastName, e);
            throw new RuntimeException("Failed to find guests by name", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return guests;
    }
    
    /**
     * Find guest by phone number
     * 
     * @param phone the phone number to search for
     * @return Guest object or null if not found
     */
    public Guest findByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_PHONE_SQL);
            stmt.setString(1, phone.trim());
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Guest guest = mapResultSetToGuest(rs);
                LOGGER.fine("Found guest with phone: " + phone);
                return guest;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding guest by phone: " + phone, e);
            throw new RuntimeException("Failed to find guest by phone", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return null;
    }
    
    /**
     * Find all guests
     * 
     * @return list of all guests
     */
    public List<Guest> findAll() {
        List<Guest> guests = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_ALL_SQL);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Guest guest = mapResultSetToGuest(rs);
                guests.add(guest);
            }
            
            LOGGER.info("Found " + guests.size() + " total guests");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all guests", e);
            throw new RuntimeException("Failed to find all guests", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return guests;
    }
    
    /**
     * Search guests by name or email
     * 
     * @param searchTerm the search term to look for in names and email
     * @return list of matching guests
     */
    public List<Guest> searchGuests(String searchTerm) {
        List<Guest> guests = new ArrayList<>();
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return guests;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(SEARCH_GUESTS_SQL);
            
            String searchPattern = "%" + searchTerm.trim() + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Guest guest = mapResultSetToGuest(rs);
                guests.add(guest);
            }
            
            LOGGER.info("Found " + guests.size() + " guests matching search term: " + searchTerm);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching guests with term: " + searchTerm, e);
            throw new RuntimeException("Failed to search guests", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return guests;
    }
    
    /**
     * Update an existing guest
     * 
     * @param guest the guest to update
     * @return the updated guest
     */
    public Guest update(Guest guest) {
        if (guest == null || guest.getId() == null || !guest.isValid()) {
            throw new IllegalArgumentException("Invalid guest data provided for update");
        }
        
        // Check if email already exists for another guest
        if (isEmailExists(guest.getEmail(), guest.getId())) {
            throw new IllegalArgumentException("Email " + guest.getEmail() + " is already used by another guest");
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(UPDATE_GUEST_SQL);
            
            stmt.setString(1, guest.getFirstName());
            stmt.setString(2, guest.getLastName());
            stmt.setString(3, guest.getEmail());
            stmt.setString(4, guest.getPhone());
            stmt.setString(5, guest.getAddress());
            stmt.setLong(6, guest.getId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating guest failed, no rows affected");
            }
            
            LOGGER.info("Successfully updated guest: " + guest.getFullName() + " (" + guest.getEmail() + ")");
            return guest;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating guest: " + guest.getEmail(), e);
            throw new RuntimeException("Failed to update guest", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Delete a guest
     * 
     * @param id the ID of the guest to delete
     * @return true if deletion was successful
     */
    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(DELETE_GUEST_SQL);
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            boolean deleted = affectedRows > 0;
            
            if (deleted) {
                LOGGER.info("Successfully deleted guest with ID: " + id);
            }
            
            return deleted;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting guest with ID: " + id, e);
            throw new RuntimeException("Failed to delete guest", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Count total number of guests
     * 
     * @return total number of guests in the database
     */
    public int countGuests() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(COUNT_GUESTS_SQL);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                LOGGER.fine("Total guest count: " + count);
                return count;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting guests", e);
            throw new RuntimeException("Failed to count guests", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return 0;
    }
    
    /**
     * Check if an email address already exists in the database
     * 
     * @param email the email to check
     * @param excludeId guest ID to exclude from the check (for updates)
     * @return true if email exists, false otherwise
     */
    public boolean isEmailExists(String email, Long excludeId) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(CHECK_EMAIL_EXISTS_SQL);
            stmt.setString(1, email.trim().toLowerCase());
            stmt.setLong(2, excludeId != null ? excludeId : -1);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking email existence: " + email, e);
            throw new RuntimeException("Failed to check email existence", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return false;
    }
    
    /**
     * Find or create a guest by email
     * This method is useful for booking processes where we want to reuse existing guest data
     * 
     * @param guest the guest data to find or create
     * @return existing guest if found, or newly created guest
     */
    public Guest findOrCreate(Guest guest) {
        if (guest == null || !guest.isValid()) {
            throw new IllegalArgumentException("Invalid guest data provided");
        }
        
        // First try to find existing guest by email
        Guest existingGuest = findByEmail(guest.getEmail());
        
        if (existingGuest != null) {
            LOGGER.info("Found existing guest: " + existingGuest.getFullName() + " (" + existingGuest.getEmail() + ")");
            return existingGuest;
        }
        
        // If not found, create new guest
        return save(guest);
    }
    
    /**
     * Validate guest information
     * This method performs comprehensive validation including email format and phone format
     * 
     * @param guest the guest to validate
     * @return true if all guest information is valid
     */
    public boolean validateGuestInfo(Guest guest) {
        if (guest == null) {
            return false;
        }
        
        // Check basic validity
        if (!guest.isValid()) {
            return false;
        }
        
        // Check email format
        if (!guest.isValidEmail(guest.getEmail())) {
            return false;
        }
        
        // Check phone format if provided
        if (!guest.isValidPhone(guest.getPhone())) {
            return false;
        }
        
        // Check if email already exists (for new guests)
        if (guest.getId() == null && isEmailExists(guest.getEmail(), null)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Map ResultSet to Guest object
     * 
     * @param rs the ResultSet to map
     * @return Guest object
     * @throws SQLException if mapping fails
     */
    private Guest mapResultSetToGuest(ResultSet rs) throws SQLException {
        Guest guest = new Guest();
        guest.setId(rs.getLong("id"));
        guest.setFirstName(rs.getString("first_name"));
        guest.setLastName(rs.getString("last_name"));
        guest.setEmail(rs.getString("email"));
        guest.setPhone(rs.getString("phone"));
        guest.setAddress(rs.getString("address"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            guest.setCreatedAt(new Date(createdAt.getTime()));
        }
        
        return guest;
    }
    
    /**
     * Close database resources safely
     * 
     * @param rs ResultSet to close
     * @param stmt Statement to close
     * @param conn Connection to return to pool
     */
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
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
            DatabaseConfig.returnConnection(conn);
        }
    }
}