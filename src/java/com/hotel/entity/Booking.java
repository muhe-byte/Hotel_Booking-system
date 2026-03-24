package com.hotel.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Booking entity representing a hotel room reservation.
 * Implements Serializable for JSF managed bean compatibility.
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class Booking implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Enumeration for booking status
     */
    public enum BookingStatus {

        /**
         *
         */
        CONFIRMED("Confirmed"),

        /**
         *
         */
        CANCELLED("Cancelled"),

        /**
         *
         */
        COMPLETED("Completed");
        
        private final String displayName;
        
        BookingStatus(String displayName) {
            this.displayName = displayName;
        }
        
        /**
         *
         * @return
         */
        public String getDisplayName() {
            return displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private Long id;
    private String bookingReference;
    private Room room;
    private Guest guest;
    private Date checkInDate;
    private Date checkOutDate;
    private int numberOfNights;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private Date bookingDate;
    private String specialRequests;
    
    /**
     * Default constructor
     */
    public Booking() {
        this.status = BookingStatus.CONFIRMED;
        this.bookingDate = new Date();
    }
    
    /**
     * Constructor with essential booking information
     * @param room
     * @param guest
     * @param checkInDate
     * @param checkOutDate
     */
    public Booking(Room room, Guest guest, Date checkInDate, Date checkOutDate) {
        this();
        this.room = room;
        this.guest = guest;
        this.checkInDate = checkInDate != null ? new Date(checkInDate.getTime()) : null;
        this.checkOutDate = checkOutDate != null ? new Date(checkOutDate.getTime()) : null;
        this.numberOfNights = calculateNumberOfNights();
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Full constructor
     * @param id
     * @param bookingReference
     * @param room
     * @param guest
     * @param totalPrice
     * @param checkOutDate
     * @param checkInDate
     * @param status
     * @param bookingDate
     * @param numberOfNights
     */
    public Booking(Long id, String bookingReference, Room room, Guest guest, 
                   Date checkInDate, Date checkOutDate, int numberOfNights, 
                   BigDecimal totalPrice, BookingStatus status, Date bookingDate) {
        this.id = id;
        this.bookingReference = bookingReference;
        this.room = room;
        this.guest = guest;
        this.checkInDate = checkInDate != null ? new Date(checkInDate.getTime()) : null;
        this.checkOutDate = checkOutDate != null ? new Date(checkOutDate.getTime()) : null;
        this.numberOfNights = numberOfNights;
        this.totalPrice = totalPrice;
        this.status = status != null ? status : BookingStatus.CONFIRMED;
        this.bookingDate = bookingDate != null ? new Date(bookingDate.getTime()) : new Date();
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
    public String getBookingReference() {
        return bookingReference;
    }
    
    /**
     *
     * @param bookingReference
     */
    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }
    
    /**
     *
     * @return
     */
    public Room getRoom() {
        return room;
    }
    
    /**
     *
     * @param room
     */
    public void setRoom(Room room) {
        this.room = room;
        // Recalculate total price when room changes
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     *
     * @return
     */
    public Guest getGuest() {
        return guest;
    }
    
    /**
     *
     * @param guest
     */
    public void setGuest(Guest guest) {
        this.guest = guest;
    }
    
    /**
     *
     * @return
     */
    public Date getCheckInDate() {
        return checkInDate != null ? new Date(checkInDate.getTime()) : null;
    }
    
    /**
     *
     * @param checkInDate
     */
    public void setCheckInDate(Date checkInDate) {
        this.checkInDate = checkInDate != null ? new Date(checkInDate.getTime()) : null;
        // Recalculate nights and total price when dates change
        this.numberOfNights = calculateNumberOfNights();
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     *
     * @return
     */
    public Date getCheckOutDate() {
        return checkOutDate != null ? new Date(checkOutDate.getTime()) : null;
    }
    
    /**
     *
     * @param checkOutDate
     */
    public void setCheckOutDate(Date checkOutDate) {
        this.checkOutDate = checkOutDate != null ? new Date(checkOutDate.getTime()) : null;
        // Recalculate nights and total price when dates change
        this.numberOfNights = calculateNumberOfNights();
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     *
     * @return
     */
    public int getNumberOfNights() {
        return numberOfNights;
    }
    
    /**
     *
     * @param numberOfNights
     */
    public void setNumberOfNights(int numberOfNights) {
        this.numberOfNights = numberOfNights;
    }
    
    /**
     *
     * @return
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     *
     * @param totalPrice
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     *
     * @return
     */
    public BookingStatus getStatus() {
        return status;
    }
    
    /**
     *
     * @param status
     */
    public void setStatus(BookingStatus status) {
        this.status = status != null ? status : BookingStatus.CONFIRMED;
    }
    
    /**
     *
     * @return
     */
    public Date getBookingDate() {
        return bookingDate != null ? new Date(bookingDate.getTime()) : null;
    }
    
    /**
     *
     * @param bookingDate
     */
    public void setBookingDate(Date bookingDate) {
        this.bookingDate = bookingDate != null ? new Date(bookingDate.getTime()) : null;
    }
    
    /**
     * Get special requests
     * @return special requests
     */
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    /**
     * Set special requests
     * @param specialRequests
     */
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    // Business Logic Methods
    
    /**
     * Calculates the number of nights between check-in and check-out dates
     * @return number of nights, or 0 if dates are invalid
     */
    public int calculateNumberOfNights() {
        if (checkInDate == null || checkOutDate == null || 
            checkOutDate.before(checkInDate) || checkOutDate.equals(checkInDate)) {
            return 0;
        }
        
        long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
        return (int) TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Calculates the total price for the booking
     * @return total price, or BigDecimal.ZERO if calculation is not possible
     */
    public BigDecimal calculateTotalPrice() {
        if (room == null || room.getPricePerNight() == null || numberOfNights <= 0) {
            return BigDecimal.ZERO;
        }
        return room.getPricePerNight().multiply(BigDecimal.valueOf(numberOfNights));
    }
    
    /**
     * Validates if the booking data is complete and valid
     * @return true if booking is valid, false otherwise
     */
    public boolean isValid() {
        return room != null && room.isValid() &&
               guest != null && guest.isValid() &&
               checkInDate != null && checkOutDate != null &&
               checkOutDate.after(checkInDate) &&
               numberOfNights > 0 &&
               totalPrice != null && totalPrice.compareTo(BigDecimal.ZERO) > 0 &&
               bookingReference != null && !bookingReference.trim().isEmpty();
    }
    
    /**
     * Validates if the booking dates are valid (future dates, check-out after check-in)
     * @return true if dates are valid, false otherwise
     */
    public boolean hasValidDates() {
        if (checkInDate == null || checkOutDate == null) {
            return false;
        }
        
        Date today = new Date();
        return checkInDate.after(today) || isSameDay(checkInDate, today) &&
               checkOutDate.after(checkInDate);
    }
    
    /**
     * Checks if the booking is active (confirmed status)
     * @return true if booking is confirmed, false otherwise
     */
    public boolean isActive() {
        return status == BookingStatus.CONFIRMED;
    }
    
    /**
     * Checks if the booking can be cancelled
     * @return true if booking can be cancelled, false otherwise
     */
    public boolean canBeCancelled() {
        return status == BookingStatus.CONFIRMED && 
               checkInDate != null && checkInDate.after(new Date());
    }
    
    /**
     * Checks if the booking can be modified
     * @return true if booking can be modified, false otherwise
     */
    public boolean canBeModified() {
        return status == BookingStatus.CONFIRMED && 
               checkInDate != null && checkInDate.after(new Date());
    }
    
    /**
     * Checks if the booking can be completed
     * @return true if booking can be completed, false otherwise
     */
    public boolean canBeCompleted() {
        return status == BookingStatus.CONFIRMED && 
               checkOutDate != null && !checkOutDate.after(new Date());
    }
    
    /**
     * Validates if a status transition is allowed
     * @param newStatus the new status to transition to
     * @return true if transition is allowed, false otherwise
     */
    public boolean isStatusTransitionValid(BookingStatus newStatus) {
        if (newStatus == null || newStatus == status) {
            return false;
        }
        
        switch (status) {
            case CONFIRMED:
                // From CONFIRMED, can go to CANCELLED or COMPLETED
                return newStatus == BookingStatus.CANCELLED || newStatus == BookingStatus.COMPLETED;
            case CANCELLED:
                // From CANCELLED, cannot transition to any other status
                return false;
            case COMPLETED:
                // From COMPLETED, cannot transition to any other status
                return false;
            default:
                return false;
        }
    }
    
    /**
     * Cancels the booking with validation
     * @return true if cancellation was successful, false otherwise
     */
    public boolean cancel() {
        if (canBeCancelled() && isStatusTransitionValid(BookingStatus.CANCELLED)) {
            this.status = BookingStatus.CANCELLED;
            return true;
        }
        return false;
    }
    
    /**
     * Marks the booking as completed with validation
     * @return true if completion was successful, false otherwise
     */
    public boolean complete() {
        if (canBeCompleted() && isStatusTransitionValid(BookingStatus.COMPLETED)) {
            this.status = BookingStatus.COMPLETED;
            return true;
        }
        return false;
    }
    
    /**
     * Gets the reason why a booking cannot be cancelled
     * @return reason string or null if booking can be cancelled
     */
    public String getCancellationRestrictionReason() {
        if (status != BookingStatus.CONFIRMED) {
            return "Only confirmed bookings can be cancelled.";
        }
        if (checkInDate == null) {
            return "Invalid booking dates.";
        }
        if (!checkInDate.after(new Date())) {
            return "Cannot cancel bookings that have already started or are in the past.";
        }
        return null; // Can be cancelled
    }
    
    /**
     * Gets the reason why a booking cannot be modified
     * @return reason string or null if booking can be modified
     */
    public String getModificationRestrictionReason() {
        if (status != BookingStatus.CONFIRMED) {
            return "Only confirmed bookings can be modified.";
        }
        if (checkInDate == null) {
            return "Invalid booking dates.";
        }
        if (!checkInDate.after(new Date())) {
            return "Cannot modify bookings that have already started or are in the past.";
        }
        return null; // Can be modified
    }
    
    /**
     * Gets booking status history description
     * @return formatted status history string
     */
    public String getStatusHistory() {
        StringBuilder history = new StringBuilder();
        history.append("Created: ").append(String.format("%tB %<te, %<tY at %<tI:%<tM %<Tp", bookingDate));
        history.append(" - Status: ").append(status.getDisplayName());
        
        if (status == BookingStatus.CANCELLED) {
            history.append(" (Cancelled)");
        } else if (status == BookingStatus.COMPLETED) {
            history.append(" (Completed)");
        }
        
        return history.toString();
    }
    
    /**
     * Gets formatted booking display string
     * @return formatted booking display string
     */
    public String getDisplayString() {
        if (room == null || guest == null) {
            return "Invalid Booking";
        }
        return String.format("Booking %s - %s for %s (%d nights)", 
                           bookingReference, room.getDisplayName(), 
                           guest.getFullName(), numberOfNights);
    }
    
    /**
     * Gets booking duration description
     * @return formatted duration string
     */
    public String getDurationDescription() {
        return String.format("%d night%s", numberOfNights, numberOfNights == 1 ? "" : "s");
    }
    
    /**
     * Checks if two dates are on the same day
     * @param date1 first date
     * @param date2 second date
     * @return true if dates are on the same day
     */
    private boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        
        long diff = Math.abs(date1.getTime() - date2.getTime());
        return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS) == 0;
    }
    
    // equals, hashCode, and toString methods
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Booking booking = (Booking) obj;
        return numberOfNights == booking.numberOfNights &&
               Objects.equals(id, booking.id) &&
               Objects.equals(bookingReference, booking.bookingReference) &&
               Objects.equals(room, booking.room) &&
               Objects.equals(guest, booking.guest) &&
               Objects.equals(checkInDate, booking.checkInDate) &&
               Objects.equals(checkOutDate, booking.checkOutDate) &&
               Objects.equals(totalPrice, booking.totalPrice) &&
               status == booking.status &&
               Objects.equals(bookingDate, booking.bookingDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, bookingReference, room, guest, checkInDate, 
                           checkOutDate, numberOfNights, totalPrice, status, bookingDate);
    }
    
    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", bookingReference='" + bookingReference + '\'' +
                ", room=" + room +
                ", guest=" + guest +
                ", checkInDate=" + checkInDate +
                ", checkOutDate=" + checkOutDate +
                ", numberOfNights=" + numberOfNights +
                ", totalPrice=" + totalPrice +
                ", status=" + status +
                ", bookingDate=" + bookingDate +
                '}';
    }
}