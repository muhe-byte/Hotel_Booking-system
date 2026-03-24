package com.hotel.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

/**
 * Room entity representing a hotel room with all its attributes.
 * Implements Serializable for JSF managed bean compatibility.
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class Room implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String roomNumber;
    private String roomType;
    private int capacity;
    private BigDecimal pricePerNight;
    private String description;
    private String amenities;
    private boolean isActive;
    private Date createdAt;
    
    /**
     * Default constructor
     */
    public Room() {
        this.isActive = true;
        this.createdAt = new Date();
    }
    
    /**
     * Constructor with essential fields
     * @param roomNumber
     * @param roomType
     * @param capacity
     * @param pricePerNight
     */
    public Room(String roomNumber, String roomType, int capacity, BigDecimal pricePerNight) {
        this();
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
    }
    
    /**
     * Full constructor
     * @param id
     * @param capacity
     * @param roomNumber
     * @param roomType
     * @param amenities
     * @param pricePerNight
     * @param createdAt
     * @param description
     * @param isActive
     */
    public Room(Long id, String roomNumber, String roomType, int capacity, 
                BigDecimal pricePerNight, String description, String amenities, 
                boolean isActive, Date createdAt) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.description = description;
        this.amenities = amenities;
        this.isActive = isActive;
        this.createdAt = createdAt != null ? new Date(createdAt.getTime()) : new Date();
    }
    
    // Getters and Setters

    /**
     *
     * @return
     */
    
    public Long getId() {
        return id;
    }
    
    /**
     *
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     *
     * @return
     */
    public String getRoomNumber() {
        return roomNumber;
    }
    
    /**
     *
     * @param roomNumber
     */
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    /**
     *
     * @return
     */
    public String getRoomType() {
        return roomType;
    }
    
    /**
     *
     * @param roomType
     */
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }
    
    /**
     *
     * @return
     */
    public int getCapacity() {
        return capacity;
    }
    
    /**
     *
     * @param capacity
     */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    /**
     *
     * @return
     */
    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }
    
    /**
     *
     * @param pricePerNight
     */
    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }
    
    /**
     *
     * @return
     */
    public String getDescription() {
        return description;
    }
    
    /**
     *
     * @param description
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     *
     * @return
     */
    public String getAmenities() {
        return amenities;
    }
    
    /**
     *
     * @param amenities
     */
    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }
    
    /**
     *
     * @return
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     *
     * @param active
     */
    public void setActive(boolean active) {
        isActive = active;
    }
    
    /**
     *
     * @return
     */
    public Date getCreatedAt() {
        return createdAt != null ? new Date(createdAt.getTime()) : null;
    }
    
    /**
     *
     * @param createdAt
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt != null ? new Date(createdAt.getTime()) : null;
    }
    
    // Business Logic Methods
    
    /**
     * Validates if the room data is complete and valid
     * @return true if room is valid, false otherwise
     */
    public boolean isValid() {
        return roomNumber != null && !roomNumber.trim().isEmpty() &&
               roomType != null && !roomType.trim().isEmpty() &&
               capacity > 0 &&
               pricePerNight != null && pricePerNight.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Calculates total price for a given number of nights
     * @param numberOfNights number of nights to stay
     * @return total price for the stay
     */
    public BigDecimal calculateTotalPrice(int numberOfNights) {
        if (pricePerNight == null || numberOfNights <= 0) {
            return BigDecimal.ZERO;
        }
        return pricePerNight.multiply(BigDecimal.valueOf(numberOfNights));
    }
    
    /**
     * Gets formatted room display name
     * @return formatted room display string
     */
    public String getDisplayName() {
        return String.format("Room %s (%s)", roomNumber, roomType);
    }
    
    // equals, hashCode, and toString methods
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Room room = (Room) obj;
        return capacity == room.capacity &&
               isActive == room.isActive &&
               Objects.equals(id, room.id) &&
               Objects.equals(roomNumber, room.roomNumber) &&
               Objects.equals(roomType, room.roomType) &&
               Objects.equals(pricePerNight, room.pricePerNight) &&
               Objects.equals(description, room.description) &&
               Objects.equals(amenities, room.amenities) &&
               Objects.equals(createdAt, room.createdAt);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, roomNumber, roomType, capacity, pricePerNight, 
                           description, amenities, isActive, createdAt);
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", roomNumber='" + roomNumber + '\'' +
                ", roomType='" + roomType + '\'' +
                ", capacity=" + capacity +
                ", pricePerNight=" + pricePerNight +
                ", description='" + description + '\'' +
                ", amenities='" + amenities + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}