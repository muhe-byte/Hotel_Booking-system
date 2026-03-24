package com.hotel.dao;

import com.hotel.entity.Room;
import com.hotel.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Room entity operations
 * Implements complex availability checking logic with date range validation
 * Supports room type filtering and sorting functionality
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class RoomDAO {
    
    private static final Logger LOGGER = Logger.getLogger(RoomDAO.class.getName());
    
    // SQL Queries
    private static final String FIND_AVAILABLE_ROOMS_SQL = 
        "SELECT r.* FROM rooms r " +
        "WHERE r.is_active = TRUE " +
        "AND (? IS NULL OR r.room_type = ?) " +
        "AND r.id NOT IN (" +
        "    SELECT DISTINCT b.room_id " +
        "    FROM bookings b " +
        "    WHERE b.booking_status = 'CONFIRMED' " +
        "    AND NOT (b.check_out_date <= ? OR b.check_in_date >= ?)" +
        ") " +
        "ORDER BY r.price_per_night ASC, r.room_number ASC";
    
    private static final String FIND_BY_ID_SQL = 
        "SELECT * FROM rooms WHERE id = ?";
    
    private static final String FIND_ALL_ACTIVE_SQL = 
        "SELECT * FROM rooms WHERE is_active = TRUE ORDER BY room_number ASC";
    
    private static final String FIND_BY_ROOM_TYPE_SQL = 
        "SELECT * FROM rooms WHERE room_type = ? AND is_active = TRUE ORDER BY price_per_night ASC";
    
    private static final String GET_ALL_ROOM_TYPES_SQL = 
        "SELECT DISTINCT room_type FROM rooms WHERE is_active = TRUE ORDER BY room_type ASC";
    
    private static final String INSERT_ROOM_SQL = 
        "INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_ROOM_SQL = 
        "UPDATE rooms SET room_number = ?, room_type = ?, capacity = ?, price_per_night = ?, " +
        "description = ?, amenities = ?, is_active = ? WHERE id = ?";
    
    private static final String DELETE_ROOM_SQL = 
        "UPDATE rooms SET is_active = FALSE WHERE id = ?";
    
    private static final String COUNT_ROOMS_BY_TYPE_SQL = 
        "SELECT COUNT(*) FROM rooms WHERE room_type = ? AND is_active = TRUE";
    
    /**
     * Find available rooms for the specified date range and optional room type
     * This is the core availability checking method that implements complex date range logic
     * 
     * @param checkInDate check-in date
     * @param checkOutDate check-out date  
     * @param roomType optional room type filter (null for all types)
     * @return list of available rooms sorted by price
     */
    public List<Room> findAvailableRooms(Date checkInDate, Date checkOutDate, String roomType) {
        List<Room> availableRooms = new ArrayList<>();
        
        if (checkInDate == null || checkOutDate == null || !checkOutDate.after(checkInDate)) {
            LOGGER.warning("Invalid date range provided for room availability search");
            return availableRooms;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_AVAILABLE_ROOMS_SQL);
            
            // Set parameters for room type filtering (twice for the OR condition)
            stmt.setString(1, roomType);
            stmt.setString(2, roomType);
            
            // Set date parameters for availability checking
            stmt.setDate(3, new java.sql.Date(checkInDate.getTime()));
            stmt.setDate(4, new java.sql.Date(checkOutDate.getTime()));
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = mapResultSetToRoom(rs);
                availableRooms.add(room);
            }
            
            LOGGER.info(String.format("Found %d available rooms for dates %s to %s, room type: %s", 
                       availableRooms.size(), checkInDate, checkOutDate, roomType));
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding available rooms", e);
            throw new RuntimeException("Failed to find available rooms", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return availableRooms;
    }
    
    /**
     * Find room by ID
     * 
     * @param id room ID
     * @return Room object or null if not found
     */
    public Room findById(Long id) {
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
                Room room = mapResultSetToRoom(rs);
                LOGGER.fine("Found room with ID: " + id);
                return room;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding room by ID: " + id, e);
            throw new RuntimeException("Failed to find room by ID", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return null;
    }
    
    /**
     * Get all active rooms
     * 
     * @return list of all active rooms
     */
    public List<Room> findAllActive() {
        List<Room> rooms = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_ALL_ACTIVE_SQL);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = mapResultSetToRoom(rs);
                rooms.add(room);
            }
            
            LOGGER.info("Found " + rooms.size() + " active rooms");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all active rooms", e);
            throw new RuntimeException("Failed to find all active rooms", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return rooms;
    }
    
    /**
     * Find rooms by room type
     * 
     * @param roomType the room type to search for
     * @return list of rooms of the specified type
     */
    public List<Room> findByRoomType(String roomType) {
        List<Room> rooms = new ArrayList<>();
        
        if (roomType == null || roomType.trim().isEmpty()) {
            return rooms;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(FIND_BY_ROOM_TYPE_SQL);
            stmt.setString(1, roomType);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = mapResultSetToRoom(rs);
                rooms.add(room);
            }
            
            LOGGER.info("Found " + rooms.size() + " rooms of type: " + roomType);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding rooms by type: " + roomType, e);
            throw new RuntimeException("Failed to find rooms by type", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return rooms;
    }
    
    /**
     * Get all distinct room types
     * 
     * @return list of all room types available in the system
     */
    public List<String> getAllRoomTypes() {
        List<String> roomTypes = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(GET_ALL_ROOM_TYPES_SQL);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                String roomType = rs.getString("room_type");
                roomTypes.add(roomType);
            }
            
            LOGGER.info("Found " + roomTypes.size() + " distinct room types");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting all room types", e);
            throw new RuntimeException("Failed to get all room types", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return roomTypes;
    }
    
    /**
     * Save a new room to the database
     * 
     * @param room the room to save
     * @return the saved room with generated ID
     */
    public Room save(Room room) {
        if (room == null || !room.isValid()) {
            throw new IllegalArgumentException("Invalid room data provided");
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet generatedKeys = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(INSERT_ROOM_SQL, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setString(1, room.getRoomNumber());
            stmt.setString(2, room.getRoomType());
            stmt.setInt(3, room.getCapacity());
            stmt.setBigDecimal(4, room.getPricePerNight());
            stmt.setString(5, room.getDescription());
            stmt.setString(6, room.getAmenities());
            stmt.setBoolean(7, room.isActive());
            stmt.setTimestamp(8, new Timestamp(room.getCreatedAt().getTime()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating room failed, no rows affected");
            }
            
            generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                room.setId(generatedKeys.getLong(1));
            } else {
                throw new SQLException("Creating room failed, no ID obtained");
            }
            
            LOGGER.info("Successfully saved room: " + room.getRoomNumber());
            return room;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving room: " + room.getRoomNumber(), e);
            throw new RuntimeException("Failed to save room", e);
        } finally {
            closeResources(generatedKeys, stmt, conn);
        }
    }
    
    /**
     * Update an existing room
     * 
     * @param room the room to update
     * @return the updated room
     */
    public Room update(Room room) {
        if (room == null || room.getId() == null || !room.isValid()) {
            throw new IllegalArgumentException("Invalid room data provided for update");
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(UPDATE_ROOM_SQL);
            
            stmt.setString(1, room.getRoomNumber());
            stmt.setString(2, room.getRoomType());
            stmt.setInt(3, room.getCapacity());
            stmt.setBigDecimal(4, room.getPricePerNight());
            stmt.setString(5, room.getDescription());
            stmt.setString(6, room.getAmenities());
            stmt.setBoolean(7, room.isActive());
            stmt.setLong(8, room.getId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating room failed, no rows affected");
            }
            
            LOGGER.info("Successfully updated room: " + room.getRoomNumber());
            return room;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating room: " + room.getRoomNumber(), e);
            throw new RuntimeException("Failed to update room", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Soft delete a room (mark as inactive)
     * 
     * @param id the ID of the room to delete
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
            stmt = conn.prepareStatement(DELETE_ROOM_SQL);
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            boolean deleted = affectedRows > 0;
            
            if (deleted) {
                LOGGER.info("Successfully deleted room with ID: " + id);
            }
            
            return deleted;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting room with ID: " + id, e);
            throw new RuntimeException("Failed to delete room", e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }
    
    /**
     * Count rooms by type
     * 
     * @param roomType the room type to count
     * @return number of active rooms of the specified type
     */
    public int countByRoomType(String roomType) {
        if (roomType == null || roomType.trim().isEmpty()) {
            return 0;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            stmt = conn.prepareStatement(COUNT_ROOMS_BY_TYPE_SQL);
            stmt.setString(1, roomType);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                LOGGER.fine("Found " + count + " rooms of type: " + roomType);
                return count;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting rooms by type: " + roomType, e);
            throw new RuntimeException("Failed to count rooms by type", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return 0;
    }
    
    /**
     * Map ResultSet to Room object
     * 
     * @param rs the ResultSet to map
     * @return Room object
     * @throws SQLException if mapping fails
     */
    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getLong("id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setRoomType(rs.getString("room_type"));
        room.setCapacity(rs.getInt("capacity"));
        room.setPricePerNight(rs.getBigDecimal("price_per_night"));
        room.setDescription(rs.getString("description"));
        room.setAmenities(rs.getString("amenities"));
        room.setActive(rs.getBoolean("is_active"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            room.setCreatedAt(new Date(createdAt.getTime()));
        }
        
        return room;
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

    public List<Room> findByRoomNumber(String roomNumber) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}