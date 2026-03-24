package com.hotel.model;

/**
 * Model alias for Booking entity
 * This class extends the entity class to maintain compatibility with test files
 * that expect imports from com.hotel.model package
 * 
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 */
public class Booking extends com.hotel.entity.Booking {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Default constructor
     */
    public Booking() {
        super();
    }
    
    /**
     * Constructor with essential booking information
     * @param room
     * @param guest
     * @param checkInDate
     * @param checkOutDate
     */
    public Booking(com.hotel.entity.Room room, com.hotel.entity.Guest guest, 
                   java.util.Date checkInDate, java.util.Date checkOutDate) {
        super(room, guest, checkInDate, checkOutDate);
    }
    
    /**
     * Full constructor
     * @param id
     * @param bookingReference
     * @param room
     * @param guest
     * @param checkInDate
     * @param checkOutDate
     * @param numberOfNights
     * @param totalPrice
     * @param status
     * @param bookingDate
     */
    public Booking(Long id, String bookingReference, com.hotel.entity.Room room, 
                   com.hotel.entity.Guest guest, java.util.Date checkInDate, 
                   java.util.Date checkOutDate, int numberOfNights, 
                   java.math.BigDecimal totalPrice, BookingStatus status, 
                   java.util.Date bookingDate) {
        super(id, bookingReference, room, guest, checkInDate, checkOutDate, 
              numberOfNights, totalPrice, status, bookingDate);
    }
}