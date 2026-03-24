package com.hotel.dao;

import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.Guest;
import com.hotel.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Booking entity operations
 * Implements booking creation with MySQL transaction support
 * Provides booking retrieval and filtering methods
 * Includes booking status management operations
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class BookingDAO {
    
    private static final Logger LOGGER = Logger.getLogger(BookingDAO.class.getName());
    
    // SQL Queries
    private static final String INSERT_BOOKING_SQL = 
        "INSERT INTO bookings (booking_reference, room_id, guest_id, check_in_date, check_out_date, " +
        "number_of_nights, total_price, booking_status, booking_date) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String FIND_BY_ID_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "WHERE b.id = ?";
    
    private static final String FIND_BY_REFERENCE_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "WHERE b.booking_reference = ?";
    
    private static final String FIND_BY_DATE_RANGE_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "WHERE b.check_in_date >= ? AND b.check_out_date <= ? " +
        "ORDER BY b.check_in_date ASC, r.room_number ASC";
    
    private static final String FIND_BY_ROOM_NUMBER_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "WHERE r.room_number = ? " +
        "ORDER BY b.check_in_date DESC";
    
    private static final String FIND_BY_GUEST_EMAIL_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "WHERE g.email = ? " +
        "ORDER BY b.booking_date DESC";
    
    private static final String FIND_BY_STATUS_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "WHERE b.booking_status = ? " +
        "ORDER BY b.check_in_date ASC";
    
    private static final String FIND_ALL_SQL = 
        "SELECT b.*, r.*, g.* FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN guests g ON b.guest_id = g.id " +
        "ORDER BY b.booking_date DESC";
    
    private static final String UPDATE_BOOKING_STATUS_SQL = 
        "UPDATE bookings SET booking_status = ? WHERE id = ?";
    
    private static final String UPDATE_BOOKING_SQL = 
        "UPDATE bookings SET room_id = ?, guest_id = ?, check_in_date = ?, check_out_date = ?, " +
        "number_of_nights = ?, total_price = ?, booking_status = ? WHERE id = ?";
    
    private static final String DELETE_BOOKING_SQL = 
        "DELETE FROM bookings WHERE id = ?";
    
    private static final String CHECK_ROOM_AVAILABILITY_SQL = 
        "SELECT COUNT(*) FROM bookings " +
        "WHERE room_id = ? AND booking_status = 'CONFIRMED' " +
        "AND NOT (check_out_date <= ? OR check_in_date >= ?)";
    
    private static final String COUNT_BOOKINGS_BY_STATUS_SQL = 
        "SELECT COUNT(*) FROM bookings WHERE booking_status = ?";
    
    /**
     * Save a new booking with transaction support
     * This method ensures data consistency by using MySQL transactions
     * 
     * @param booking the booking to save
     * @return the saved booking with generated ID
     */
    public Booking save(Booking booking) {
        if (booking == null || !booking.isValid()) {
            throw new IllegalArgumentException("Invalid booking data provided");
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet generatedKeys = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            // Start transaction
            conn.setAutoCommit(false);
            
            // First, verify room availability one more time
            if (!isRoomAvailable(conn, booking.getRoom().getId(), 
                               booking.getCheckInDate(), booking.getCheckOutDate())) {
                throw new SQLException("Room is no longer available for the selected dates");
            }
            
            stmt = conn.prepareStatement(INSERT_BOOKING_SQL, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setString(1, booking.getBookingReference());
            stmt.setLong(2, booking.getRoom().getId());
            stmt.setLong(3, booking.getGuest().getId());
            stmt.setDate(4, new java.sql.Date(booking.getCheckInDate().getTime()));
            stmt.setDate(5, new java.sql.Date(booking.getCheckOutDate().getTime()));
            stmt.setInt(6, booking.getNumberOfNights());
            stmt.setBigDecimal(7, booking.getTotalPrice());
            stmt.setString(8, booking.getStatus().name());
            stmt.setTimestamp(9, new Timestamp(booking.getBookingDate().getTime()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating booking failed, no rows affected");
            }
            
            generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                booking.setId(generatedKeys.getLong(1));
            } else {
                throw new SQLException("Creating booking failed, no ID obtained");
            }
            
            // Commit transaction
            conn.commit();
            
            LOGGER.info("Successfully saved booking: " + booking.getBookingReference());
            return booking;
            
        } catch (SQLException e) {
            // Rollback transaction on error
            if (conn != null) {
                try {
                    conn.rollback();
                    LOGGER.warning("Transaction rolled back due to error");
                } catch (SQLException rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Error rolling back transaction", rollbackEx);
                }
            }
            LOGGER.log(Level.SEVERE, "Error saving booking: " + booking.getBookingReference(), e);
            throw new RuntimeException("Failed to save booking", e);
        } finally {
            // Restore auto-commit
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error restoring auto-commit", e);
                }
            }
            closeResources(generatedKeys, stmt, conn);
        }
    }
    
    /**
     * Find booking by ID
     * 
     * @param id booking ID
     * @return Booking object or null if not found
     */
    public Booking findById(Long id) {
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
                Booking booking = mapResultSetToBooking(rs);
                LOGGER.fine("Found booking with ID: " + id);
                return booking;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding booking by ID: " + id, e);
            throw new RuntimeException("Failed to find booking by ID", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return null;
    }
    
    /**
     * Find booking by reference number
     * 
     * @param bookingReference the booking reference to search for
     * @return Booking object or null if not found
     */
    public Booking findByReference(String bookingReference) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            return null;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_REFERENCE_SQL);
            stmt.setString(1, bookingReference);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Booking booking = mapResultSetToBooking(rs);
                LOGGER.fine("Found booking with reference: " + bookingReference);
                return booking;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding booking by reference: " + bookingReference, e);
            throw new RuntimeException("Failed to find booking by reference", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return null;
    }
    
    /**
     * Find bookings within a date range
     * 
     * @param startDate start date of the range
     * @param endDate end date of the range
     * @return list of bookings within the date range
     */
    public List<Booking> findByDateRange(Date startDate, Date endDate) {
        List<Booking> bookings = new ArrayList<>();
        
        if (startDate == null || endDate == null || endDate.before(startDate)) {
            LOGGER.warning("Invalid date range provided for booking search");
            return bookings;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_DATE_RANGE_SQL);
            stmt.setDate(1, new java.sql.Date(startDate.getTime()));
            stmt.setDate(2, new java.sql.Date(endDate.getTime()));
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Booking booking = mapResultSetToBooking(rs);
                bookings.add(booking);
            }
            
            LOGGER.info(String.format("Found %d bookings for date range %s to %s", 
                       bookings.size(), startDate, endDate));
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by date range", e);
            throw new RuntimeException("Failed to find bookings by date range", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return bookings;
    }
    
    /**
     * Find bookings by room number
     * 
     * @param roomNumber the room number to search for
     * @return list of bookings for the specified room
     */
    public List<Booking> findByRoomNumber(String roomNumber) {
        List<Booking> bookings = new ArrayList<>();
        
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            return bookings;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_ROOM_NUMBER_SQL);
            stmt.setString(1, roomNumber);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Booking booking = mapResultSetToBooking(rs);
                bookings.add(booking);
            }
            
            LOGGER.info("Found " + bookings.size() + " bookings for room: " + roomNumber);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by room number: " + roomNumber, e);
            throw new RuntimeException("Failed to find bookings by room number", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return bookings;
    }
    
    /**
     * Find bookings by guest email
     * 
     * @param email the guest email to search for
     * @return list of bookings for the specified guest
     */
    public List<Booking> findByGuestEmail(String email) {
        List<Booking> bookings = new ArrayList<>();
        
        if (email == null || email.trim().isEmpty()) {
            return bookings;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_GUEST_EMAIL_SQL);
            stmt.setString(1, email);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Booking booking = mapResultSetToBooking(rs);
                bookings.add(booking);
            }
            
            LOGGER.info("Found " + bookings.size() + " bookings for guest: " + email);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by guest email: " + email, e);
            throw new RuntimeException("Failed to find bookings by guest email", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return bookings;
    }
    
    /**
     * Find bookings by status
     * 
     * @param status the booking status to search for
     * @return list of bookings with the specified status
     */
    public List<Booking> findByStatus(Booking.BookingStatus status) {
        List<Booking> bookings = new ArrayList<>();
        
        if (status == null) {
            return bookings;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_STATUS_SQL);
            stmt.setString(1, status.name());
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Booking booking = mapResultSetToBooking(rs);
                bookings.add(booking);
            }
            
            LOGGER.info("Found " + bookings.size() + " bookings with status: " + status);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by status: " + status, e);
            throw new RuntimeException("Failed to find bookings by status", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return bookings;
    }
    
    /**
     * Find all bookings
     * 
     * @return list of all bookings
     */
    public List<Booking> findAll() {
        List<Booking> bookings = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_ALL_SQL);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Booking booking = mapResultSetToBooking(rs);
                bookings.add(booking);
            }
            
            LOGGER.info("Found " + bookings.size() + " total bookings");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all bookings", e);
            throw new RuntimeException("Failed to find all bookings", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return bookings;
    }
    
    /**
     * Update booking status
     * 
     * @param bookingId the booking ID
     * @param newStatus the new status
     * @return true if update was successful
     */
    public boolean updateStatus(Long bookingId, Booking.BookingStatus newStatus) {
        if (bookingId == null || newStatus == null) {
            return false;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(UPDATE_BOOKING_STATUS_SQL);
            stmt.setString(1, newStatus.name());
            stmt.setLong(2, bookingId);
            
            int affectedRows = stmt.executeUpdate();
            boolean updated = affectedRows > 0;
            
            if (updated) {
                LOGGER.info("Successfully updated booking status for ID: " + bookingId + " to " + newStatus);
            }
            
            return updated;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating booking status for ID: " + bookingId, e);
            throw new RuntimeException("Failed to update booking status", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Update an existing booking
     * 
     * @param booking the booking to update
     * @return the updated booking
     */
    public Booking update(Booking booking) {
        if (booking == null || booking.getId() == null || !booking.isValid()) {
            throw new IllegalArgumentException("Invalid booking data provided for update");
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            // Start transaction
            conn.setAutoCommit(false);
            
            stmt = conn.prepareStatement(UPDATE_BOOKING_SQL);
            
            stmt.setLong(1, booking.getRoom().getId());
            stmt.setLong(2, booking.getGuest().getId());
            stmt.setDate(3, new java.sql.Date(booking.getCheckInDate().getTime()));
            stmt.setDate(4, new java.sql.Date(booking.getCheckOutDate().getTime()));
            stmt.setInt(5, booking.getNumberOfNights());
            stmt.setBigDecimal(6, booking.getTotalPrice());
            stmt.setString(7, booking.getStatus().name());
            stmt.setLong(8, booking.getId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating booking failed, no rows affected");
            }
            
            // Commit transaction
            conn.commit();
            
            LOGGER.info("Successfully updated booking: " + booking.getBookingReference());
            return booking;
            
        } catch (SQLException e) {
            // Rollback transaction on error
            if (conn != null) {
                try {
                    conn.rollback();
                    LOGGER.warning("Transaction rolled back due to error");
                } catch (SQLException rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Error rolling back transaction", rollbackEx);
                }
            }
            LOGGER.log(Level.SEVERE, "Error updating booking: " + booking.getBookingReference(), e);
            throw new RuntimeException("Failed to update booking", e);
        } finally {
            // Restore auto-commit
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error restoring auto-commit", e);
                }
            }
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Delete a booking
     * 
     * @param id the ID of the booking to delete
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
            stmt = conn.prepareStatement(DELETE_BOOKING_SQL);
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            boolean deleted = affectedRows > 0;
            
            if (deleted) {
                LOGGER.info("Successfully deleted booking with ID: " + id);
            }
            
            return deleted;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting booking with ID: " + id, e);
            throw new RuntimeException("Failed to delete booking", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Count bookings by status
     * 
     * @param status the booking status to count
     * @return number of bookings with the specified status
     */
    public int countByStatus(Booking.BookingStatus status) {
        if (status == null) {
            return 0;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(COUNT_BOOKINGS_BY_STATUS_SQL);
            stmt.setString(1, status.name());
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                LOGGER.fine("Found " + count + " bookings with status: " + status);
                return count;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting bookings by status: " + status, e);
            throw new RuntimeException("Failed to count bookings by status", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return 0;
    }
    
    /**
     * Check if a room is available for the specified date range
     * This method is used within transactions to prevent double-booking
     * 
     * @param conn database connection (for transaction support)
     * @param roomId the room ID to check
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return true if room is available, false otherwise
     */
    private boolean isRoomAvailable(Connection conn, Long roomId, Date checkInDate, Date checkOutDate) 
            throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conn.prepareStatement(CHECK_ROOM_AVAILABILITY_SQL);
            stmt.setLong(1, roomId);
            stmt.setDate(2, new java.sql.Date(checkInDate.getTime()));
            stmt.setDate(3, new java.sql.Date(checkOutDate.getTime()));
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                int conflictCount = rs.getInt(1);
                return conflictCount == 0;
            }
            
            return false;
            
        } finally {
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
        }
    }
    
    /**
     * Map ResultSet to Booking object with associated Room and Guest
     * 
     * @param rs the ResultSet to map
     * @return Booking object
     * @throws SQLException if mapping fails
     */
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        // Map Room data
        Room room = new Room();
        room.setId(rs.getLong("r.id"));
        room.setRoomNumber(rs.getString("r.room_number"));
        room.setRoomType(rs.getString("r.room_type"));
        room.setCapacity(rs.getInt("r.capacity"));
        room.setPricePerNight(rs.getBigDecimal("r.price_per_night"));
        room.setDescription(rs.getString("r.description"));
        room.setAmenities(rs.getString("r.amenities"));
        room.setActive(rs.getBoolean("r.is_active"));
        
        Timestamp roomCreatedAt = rs.getTimestamp("r.created_at");
        if (roomCreatedAt != null) {
            room.setCreatedAt(new Date(roomCreatedAt.getTime()));
        }
        
        // Map Guest data
        Guest guest = new Guest();
        guest.setId(rs.getLong("g.id"));
        guest.setFirstName(rs.getString("g.first_name"));
        guest.setLastName(rs.getString("g.last_name"));
        guest.setEmail(rs.getString("g.email"));
        guest.setPhone(rs.getString("g.phone"));
        guest.setAddress(rs.getString("g.address"));
        
        Timestamp guestCreatedAt = rs.getTimestamp("g.created_at");
        if (guestCreatedAt != null) {
            guest.setCreatedAt(new Date(guestCreatedAt.getTime()));
        }
        
        // Map Booking data
        Booking booking = new Booking();
        booking.setId(rs.getLong("b.id"));
        booking.setBookingReference(rs.getString("b.booking_reference"));
        booking.setRoom(room);
        booking.setGuest(guest);
        
        Date checkInDate = rs.getDate("b.check_in_date");
        if (checkInDate != null) {
            booking.setCheckInDate(new Date(checkInDate.getTime()));
        }
        
        Date checkOutDate = rs.getDate("b.check_out_date");
        if (checkOutDate != null) {
            booking.setCheckOutDate(new Date(checkOutDate.getTime()));
        }
        
        booking.setNumberOfNights(rs.getInt("b.number_of_nights"));
        booking.setTotalPrice(rs.getBigDecimal("b.total_price"));
        
        String statusStr = rs.getString("b.booking_status");
        if (statusStr != null) {
            booking.setStatus(Booking.BookingStatus.valueOf(statusStr));
        }
        
        Timestamp bookingDate = rs.getTimestamp("b.booking_date");
        if (bookingDate != null) {
            booking.setBookingDate(new Date(bookingDate.getTime()));
        }
        
        return booking;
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