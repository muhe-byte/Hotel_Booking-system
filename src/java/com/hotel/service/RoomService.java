package com.hotel.service;

import com.hotel.dao.RoomDAO;
import com.hotel.entity.Room;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service layer for Room operations
 * Implements room search with date range validation
 * Provides room type filtering and availability checking
 * Includes room details retrieval methods
 * 
 * Requirements: 2.1, 2.2, 2.4, 2.5
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class RoomService {
    
    private static final Logger LOGGER = Logger.getLogger(RoomService.class.getName());
    
    private final RoomDAO roomDAO;
    
    /**
     * Constructor with dependency injection
     */
    public RoomService() {
        this.roomDAO = new RoomDAO();
    }
    
    /**
     * Constructor for testing with DAO injection
     * @param roomDAO
     */
    public RoomService(RoomDAO roomDAO) {
        this.roomDAO = roomDAO;
    }
    
    /**
     * Find available rooms for the specified date range and optional room type
     * Implements complex availability checking with date range validation
     * 
     * Requirements: 2.1, 2.2, 2.5
     * 
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @param roomType optional room type filter (null for all types)
     * @return list of available rooms sorted by price
     * @throws IllegalArgumentException if date validation fails
     */
    public List<Room> findAvailableRooms(Date checkInDate, Date checkOutDate, String roomType) {
        LOGGER.info(String.format("Searching for available rooms: checkIn=%s, checkOut=%s, roomType=%s", 
                   checkInDate, checkOutDate, roomType));
        
        // Validate date range
        validateDateRange(checkInDate, checkOutDate);
        
        try {
            List<Room> availableRooms = roomDAO.findAvailableRooms(checkInDate, checkOutDate, roomType);
            
            LOGGER.info(String.format("Found %d available rooms for the specified criteria", 
                       availableRooms.size()));
            
            return availableRooms;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding available rooms", e);
            throw new RuntimeException("Failed to find available rooms", e);
        }
    }
    
    /**
     * Get room by ID with validation
     * 
     * Requirements: 2.4
     * 
     * @param roomId the room ID to retrieve
     * @return Room object or null if not found
     * @throws IllegalArgumentException if roomId is null
     */
    public Room getRoomById(Long roomId) {
        if (roomId == null) {
            throw new IllegalArgumentException("Room ID cannot be null");
        }
        
        LOGGER.fine("Retrieving room with ID: " + roomId);
        
        try {
            Room room = roomDAO.findById(roomId);
            
            if (room == null) {
                LOGGER.warning("Room not found with ID: " + roomId);
            } else {
                LOGGER.fine("Successfully retrieved room: " + room.getDisplayName());
            }
            
            return room;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving room by ID: " + roomId, e);
            throw new RuntimeException("Failed to retrieve room", e);
        }
    }
    
    /**
     * Get all available room types
     * 
     * Requirements: 2.5
     * 
     * @return list of all room types available in the system
     */
    public List<String> getAllRoomTypes() {
        LOGGER.fine("Retrieving all room types");
        
        try {
            List<String> roomTypes = roomDAO.getAllRoomTypes();
            
            LOGGER.info("Found " + roomTypes.size() + " room types");
            
            return roomTypes;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving room types", e);
            throw new RuntimeException("Failed to retrieve room types", e);
        }
    }
    
    /**
     * Get rooms by room type
     * 
     * Requirements: 2.5
     * 
     * @param roomType the room type to filter by
     * @return list of rooms of the specified type
     * @throws IllegalArgumentException if roomType is null or empty
     */
    public List<Room> getRoomsByType(String roomType) {
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new IllegalArgumentException("Room type cannot be null or empty");
        }
        
        LOGGER.fine("Retrieving rooms of type: " + roomType);
        
        try {
            List<Room> rooms = roomDAO.findByRoomType(roomType);
            
            LOGGER.info(String.format("Found %d rooms of type: %s", rooms.size(), roomType));
            
            return rooms;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving rooms by type: " + roomType, e);
            throw new RuntimeException("Failed to retrieve rooms by type", e);
        }
    }
    
    /**
     * Get all active rooms
     * 
     * Requirements: 2.4
     * 
     * @return list of all active rooms
     */
    public List<Room> getAllActiveRooms() {
        LOGGER.fine("Retrieving all active rooms");
        
        try {
            List<Room> rooms = roomDAO.findAllActive();
            
            LOGGER.info("Found " + rooms.size() + " active rooms");
            
            return rooms;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all active rooms", e);
            throw new RuntimeException("Failed to retrieve active rooms", e);
        }
    }
    
    /**
     * Calculate total price for a room and number of nights
     * 
     * Requirements: 2.4
     * 
     * @param room the room to calculate price for
     * @param numberOfNights number of nights to stay
     * @return total price for the stay
     * @throws IllegalArgumentException if parameters are invalid
     */
    public BigDecimal calculateTotalPrice(Room room, int numberOfNights) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        
        if (numberOfNights <= 0) {
            throw new IllegalArgumentException("Number of nights must be positive");
        }
        
        if (room.getPricePerNight() == null) {
            throw new IllegalArgumentException("Room price per night is not set");
        }
        
        BigDecimal totalPrice = room.calculateTotalPrice(numberOfNights);
        
        LOGGER.fine(String.format("Calculated total price for room %s (%d nights): %s", 
                   room.getRoomNumber(), numberOfNights, totalPrice));
        
        return totalPrice;
    }
    
    /**
     * Calculate number of nights between two dates
     * 
     * Requirements: 2.1
     * 
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return number of nights
     * @throws IllegalArgumentException if date validation fails
     */
    public int calculateNumberOfNights(Date checkInDate, Date checkOutDate) {
        validateDateRange(checkInDate, checkOutDate);
        
        long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
        int numberOfNights = (int) (diffInMillies / (1000 * 60 * 60 * 24));
        
        LOGGER.fine(String.format("Calculated %d nights between %s and %s", 
                   numberOfNights, checkInDate, checkOutDate));
        
        return numberOfNights;
    }
    
    /**
     * Check if a specific room is available for the given date range
     * 
     * Requirements: 2.1, 2.2
     * 
     * @param roomId the room ID to check
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return true if room is available, false otherwise
     * @throws IllegalArgumentException if parameters are invalid
     */
    public boolean isRoomAvailable(Long roomId, Date checkInDate, Date checkOutDate) {
        if (roomId == null) {
            throw new IllegalArgumentException("Room ID cannot be null");
        }
        
        validateDateRange(checkInDate, checkOutDate);
        
        try {
            // Get the room first to ensure it exists and is active
            Room room = roomDAO.findById(roomId);
            if (room == null || !room.isActive()) {
                return false;
            }
            
            // Check availability by searching for available rooms of this type
            List<Room> availableRooms = roomDAO.findAvailableRooms(checkInDate, checkOutDate, room.getRoomType());
            
            // Check if our specific room is in the available list
            boolean isAvailable = availableRooms.stream()
                    .anyMatch(availableRoom -> availableRoom.getId().equals(roomId));
            
            LOGGER.fine(String.format("Room %d availability check: %s", roomId, isAvailable));
            
            return isAvailable;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error checking room availability for ID: " + roomId, e);
            throw new RuntimeException("Failed to check room availability", e);
        }
    }
    
    /**
     * Get count of rooms by type
     * 
     * Requirements: 2.5
     * 
     * @param roomType the room type to count
     * @return number of active rooms of the specified type
     * @throws IllegalArgumentException if roomType is null or empty
     */
    public int getRoomCountByType(String roomType) {
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new IllegalArgumentException("Room type cannot be null or empty");
        }
        
        try {
            int count = roomDAO.countByRoomType(roomType);
            
            LOGGER.fine(String.format("Room count for type %s: %d", roomType, count));
            
            return count;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error counting rooms by type: " + roomType, e);
            throw new RuntimeException("Failed to count rooms by type", e);
        }
    }
    
    /**
     * Validate date range for room searches
     * 
     * Requirements: 2.1, 2.2
     * 
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @throws IllegalArgumentException if date validation fails
     */
    private void validateDateRange(Date checkInDate, Date checkOutDate) {
        if (checkInDate == null) {
            throw new IllegalArgumentException("Check-in date cannot be null");
        }
        
        if (checkOutDate == null) {
            throw new IllegalArgumentException("Check-out date cannot be null");
        }
        
        if (!checkOutDate.after(checkInDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
        
        // Check if check-in date is not in the past (allow today)
        Date today = new Date();
        Date todayStart = new Date(today.getYear(), today.getMonth(), today.getDate());
        
        if (checkInDate.before(todayStart)) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }
        
        LOGGER.fine(String.format("Date range validation passed: %s to %s", checkInDate, checkOutDate));
    }
}