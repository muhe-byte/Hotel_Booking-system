package com.hotel.model;

/**
 * Model alias for Room entity
 * This class extends the entity class to maintain compatibility with test files
 * that expect imports from com.hotel.model package
 * 
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 */
public class Room extends com.hotel.entity.Room {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Default constructor
     */
    public Room() {
        super();
    }
    
    /**
     * Constructor with essential fields
     * @param roomNumber
     * @param roomType
     * @param capacity
     * @param pricePerNight
     */
    public Room(String roomNumber, String roomType, int capacity, java.math.BigDecimal pricePerNight) {
        super(roomNumber, roomType, capacity, pricePerNight);
    }
    
    /**
     * Full constructor
     * @param id
     * @param roomNumber
     * @param roomType
     * @param capacity
     * @param pricePerNight
     * @param description
     * @param amenities
     * @param isActive
     * @param createdAt
     */
    public Room(Long id, String roomNumber, String roomType, int capacity, 
                java.math.BigDecimal pricePerNight, String description, String amenities, 
                boolean isActive, java.util.Date createdAt) {
        super(id, roomNumber, roomType, capacity, pricePerNight, description, 
              amenities, isActive, createdAt);
    }
}