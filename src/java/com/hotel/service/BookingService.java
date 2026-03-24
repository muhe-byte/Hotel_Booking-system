package com.hotel.service;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.Guest;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service layer for Booking operations
 * Implements booking creation with double-booking prevention
 * Provides booking reference generation and validation
 * Includes price calculation and booking confirmation logic
 * 
 * Requirements: 3.3, 3.4, 3.5, 4.2, 4.3
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class BookingService {
    
    private static final Logger LOGGER = Logger.getLogger(BookingService.class.getName());
    
    private final BookingDAO bookingDAO;
    private final RoomDAO roomDAO;
    
    /**
     * Constructor with dependency injection
     */
    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.roomDAO = new RoomDAO();
    }
    
    /**
     * Constructor for testing with DAO injection
     * @param bookingDAO
     * @param roomDAO
     */
    public BookingService(BookingDAO bookingDAO, RoomDAO roomDAO) {
        this.bookingDAO = bookingDAO;
        this.roomDAO = roomDAO;
    }
    
    /**
     * Create a new booking with double-booking prevention
     * Implements comprehensive validation and transaction support
     * 
     * Requirements: 3.3, 3.4, 4.2
     * 
     * @param room the room to book
     * @param guest the guest making the booking
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return the created booking with generated reference
     * @throws IllegalArgumentException if validation fails
     * @throws RuntimeException if booking creation fails
     */
    public Booking createBooking(Room room, Guest guest, Date checkInDate, Date checkOutDate) {
        LOGGER.info(String.format("Creating booking for room %s, guest %s, dates %s to %s", 
                   room != null ? room.getRoomNumber() : "null", 
                   guest != null ? guest.getFullName() : "null", 
                   checkInDate, checkOutDate));
        
        // Validate input parameters
        validateBookingParameters(room, guest, checkInDate, checkOutDate);
        
        // Perform final availability check to prevent double-booking
        if (!verifyRoomAvailability(room, checkInDate, checkOutDate)) {
            throw new IllegalArgumentException("Room is no longer available for the selected dates");
        }
        
        try {
            // Create booking object
            Booking booking = new Booking(room, guest, checkInDate, checkOutDate);
            
            // Generate unique booking reference
            String bookingReference = generateBookingReference();
            booking.setBookingReference(bookingReference);
            
            // Calculate and set total price
            BigDecimal totalPrice = calculateBookingPrice(room, checkInDate, checkOutDate);
            booking.setTotalPrice(totalPrice);
            
            // Set booking status and date
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            booking.setBookingDate(new Date());
            
            // Save booking to database (with transaction support)
            Booking savedBooking = bookingDAO.save(booking);
            
            LOGGER.info(String.format("Successfully created booking: %s", savedBooking.getBookingReference()));
            
            return savedBooking;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating booking", e);
            throw new RuntimeException("Failed to create booking", e);
        }
    }
    
    /**
     * Create booking from existing booking object
     * This overloaded method accepts a pre-configured Booking object
     * 
     * @param booking the booking object to save
     * @return saved booking with generated ID and reference
     * @throws RuntimeException if booking creation fails
     */
    public Booking createBooking(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        
        try {
            LOGGER.info("Creating booking from existing booking object");
            
            // Generate unique booking reference if not set
            if (booking.getBookingReference() == null || booking.getBookingReference().trim().isEmpty()) {
                String bookingReference = generateBookingReference();
                booking.setBookingReference(bookingReference);
            }
            
            // Set booking date if not set
            if (booking.getBookingDate() == null) {
                booking.setBookingDate(new Date());
            }
            
            // Set status if not set
            if (booking.getStatus() == null) {
                booking.setStatus(Booking.BookingStatus.CONFIRMED);
            }
            
            // Recalculate total price if needed
            if (booking.getTotalPrice() == null && booking.getRoom() != null) {
                BigDecimal totalPrice = calculateBookingPrice(booking.getRoom(), 
                    booking.getCheckInDate(), booking.getCheckOutDate());
                booking.setTotalPrice(totalPrice);
            }
            
            // Save booking to database
            Booking savedBooking = bookingDAO.save(booking);
            
            LOGGER.info(String.format("Successfully created booking: %s", savedBooking.getBookingReference()));
            
            return savedBooking;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating booking from object", e);
            throw new RuntimeException("Failed to create booking", e);
        }
    }
    
    /**
     * Verify room availability one final time before booking confirmation
     * This prevents double-booking in concurrent scenarios
     * 
     * Requirements: 3.3, 4.2
     * 
     * @param room the room to check
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return true if room is available, false otherwise
     */
    public boolean verifyRoomAvailability(Room room, Date checkInDate, Date checkOutDate) {
        if (room == null || checkInDate == null || checkOutDate == null) {
            return false;
        }
        
        try {
            // Get available rooms for the date range and room type
            List<Room> availableRooms = roomDAO.findAvailableRooms(checkInDate, checkOutDate, room.getRoomType());
            
            // Check if our specific room is in the available list
            boolean isAvailable = availableRooms.stream()
                    .anyMatch(availableRoom -> availableRoom.getId().equals(room.getId()));
            
            LOGGER.fine(String.format("Final availability check for room %s: %s", 
                       room.getRoomNumber(), isAvailable));
            
            return isAvailable;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error verifying room availability", e);
            return false;
        }
    }
    
    /**
     * Generate unique booking reference
     * 
     * Requirements: 3.5
     * 
     * @return unique booking reference string
     */
    public String generateBookingReference() {
        // Generate a unique reference using timestamp and UUID
        String timestamp = String.valueOf(System.currentTimeMillis() % 1000000);
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String reference = "BK" + timestamp + uuid;
        
        // Ensure uniqueness by checking against existing bookings
        int attempts = 0;
        while (attempts < 5 && bookingDAO.findByReference(reference) != null) {
            uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            reference = "BK" + timestamp + uuid;
            attempts++;
        }
        
        if (attempts >= 5) {
            // Fallback to pure UUID if we can't generate unique reference
            reference = "BK" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        }
        
        LOGGER.fine("Generated booking reference: " + reference);
        
        return reference;
    }
    
    /**
     * Calculate total price for a booking
     * 
     * Requirements: 4.3
     * 
     * @param room the room being booked
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return total price for the booking
     * @throws IllegalArgumentException if calculation parameters are invalid
     */
    public BigDecimal calculateBookingPrice(Room room, Date checkInDate, Date checkOutDate) {
        if (room == null || room.getPricePerNight() == null) {
            throw new IllegalArgumentException("Room or room price is null");
        }
        
        if (checkInDate == null || checkOutDate == null || !checkOutDate.after(checkInDate)) {
            throw new IllegalArgumentException("Invalid date range for price calculation");
        }
        
        // Calculate number of nights
        long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
        int numberOfNights = (int) (diffInMillies / (1000 * 60 * 60 * 24));
        
        if (numberOfNights <= 0) {
            throw new IllegalArgumentException("Number of nights must be positive");
        }
        
        // Calculate total price: room rate * number of nights
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(numberOfNights));
        
        LOGGER.fine(String.format("Calculated booking price: %s per night × %d nights = %s", 
                   room.getPricePerNight(), numberOfNights, totalPrice));
        
        return totalPrice;
    }
    
    /**
     * Find booking by reference number
     * 
     * Requirements: 3.5
     * 
     * @param bookingReference the booking reference to search for
     * @return Booking object or null if not found
     * @throws IllegalArgumentException if reference is null or empty
     */
    public Booking findBookingByReference(String bookingReference) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking != null) {
                LOGGER.fine("Found booking with reference: " + bookingReference);
            } else {
                LOGGER.warning("No booking found with reference: " + bookingReference);
            }
            
            return booking;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding booking by reference: " + bookingReference, e);
            throw new RuntimeException("Failed to find booking by reference", e);
        }
    }
    
    /**
     * Find bookings by date range
     * 
     * Requirements: 3.4
     * 
     * @param startDate start date of the range
     * @param endDate end date of the range
     * @return list of bookings within the date range
     * @throws IllegalArgumentException if date range is invalid
     */
    public List<Booking> findBookingsByDateRange(Date startDate, Date endDate) {
        if (startDate == null || endDate == null || endDate.before(startDate)) {
            throw new IllegalArgumentException("Invalid date range provided");
        }
        
        try {
            List<Booking> bookings = bookingDAO.findByDateRange(startDate, endDate);
            
            LOGGER.info(String.format("Found %d bookings for date range %s to %s", 
                       bookings.size(), startDate, endDate));
            
            return bookings;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by date range", e);
            throw new RuntimeException("Failed to find bookings by date range", e);
        }
    }
    
    /**
     * Find bookings by guest email
     * 
     * Requirements: 3.4
     * 
     * @param email the guest email to search for
     * @return list of bookings for the specified guest
     * @throws IllegalArgumentException if email is null or empty
     */
    public List<Booking> findBookingsByGuestEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest email cannot be null or empty");
        }
        
        try {
            List<Booking> bookings = bookingDAO.findByGuestEmail(email);
            
            LOGGER.info(String.format("Found %d bookings for guest: %s", bookings.size(), email));
            
            return bookings;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by guest email: " + email, e);
            throw new RuntimeException("Failed to find bookings by guest email", e);
        }
    }
    
    /**
     * Cancel a booking
     * 
     * Requirements: 4.2
     * 
     * @param bookingReference the booking reference to cancel
     * @return true if cancellation was successful, false otherwise
     * @throws IllegalArgumentException if reference is null or empty
     */
    public boolean cancelBooking(String bookingReference) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking == null) {
                LOGGER.warning("Cannot cancel booking - not found: " + bookingReference);
                return false;
            }
            
            if (!booking.canBeCancelled()) {
                LOGGER.warning("Cannot cancel booking - not eligible for cancellation: " + bookingReference);
                return false;
            }
            
            boolean cancelled = bookingDAO.updateStatus(booking.getId(), Booking.BookingStatus.CANCELLED);
            
            if (cancelled) {
                LOGGER.info("Successfully cancelled booking: " + bookingReference);
            }
            
            return cancelled;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error cancelling booking: " + bookingReference, e);
            throw new RuntimeException("Failed to cancel booking", e);
        }
    }
    
    /**
     * Update booking status with comprehensive validation
     * 
     * Requirements: 4.2
     * 
     * @param bookingReference the booking reference
     * @param newStatus the new status
     * @param reason optional reason for the status change
     * @return true if update was successful, false otherwise
     * @throws IllegalArgumentException if parameters are invalid
     */
    public boolean updateBookingStatus(String bookingReference, Booking.BookingStatus newStatus, String reason) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        if (newStatus == null) {
            throw new IllegalArgumentException("New status cannot be null");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking == null) {
                LOGGER.warning("Cannot update booking status - not found: " + bookingReference);
                return false;
            }
            
            // Validate status transition
            if (!booking.isStatusTransitionValid(newStatus)) {
                LOGGER.warning(String.format("Invalid status transition for booking %s: %s -> %s", 
                             bookingReference, booking.getStatus(), newStatus));
                return false;
            }
            
            // Perform additional validation based on new status
            if (newStatus == Booking.BookingStatus.CANCELLED && !booking.canBeCancelled()) {
                LOGGER.warning("Cannot cancel booking - not eligible: " + bookingReference);
                return false;
            }
            
            if (newStatus == Booking.BookingStatus.COMPLETED && !booking.canBeCompleted()) {
                LOGGER.warning("Cannot complete booking - not eligible: " + bookingReference);
                return false;
            }
            
            boolean updated = bookingDAO.updateStatus(booking.getId(), newStatus);
            
            if (updated) {
                LOGGER.info(String.format("Successfully updated booking %s status to %s%s", 
                           bookingReference, newStatus, 
                           reason != null ? " (Reason: " + reason + ")" : ""));
            }
            
            return updated;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating booking status: " + bookingReference, e);
            throw new RuntimeException("Failed to update booking status", e);
        }
    }
    
    /**
     * Cancel a booking with validation and reason tracking
     * 
     * Requirements: 4.2
     * 
     * @param bookingReference the booking reference to cancel
     * @param reason optional reason for cancellation
     * @return true if cancellation was successful, false otherwise
     * @throws IllegalArgumentException if reference is null or empty
     */
    public boolean cancelBookingWithReason(String bookingReference, String reason) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking == null) {
                LOGGER.warning("Cannot cancel booking - not found: " + bookingReference);
                return false;
            }
            
            String restrictionReason = booking.getCancellationRestrictionReason();
            if (restrictionReason != null) {
                LOGGER.warning("Cannot cancel booking - " + restrictionReason + ": " + bookingReference);
                return false;
            }
            
            boolean cancelled = bookingDAO.updateStatus(booking.getId(), Booking.BookingStatus.CANCELLED);
            
            if (cancelled) {
                LOGGER.info(String.format("Successfully cancelled booking: %s%s", 
                           bookingReference, reason != null ? " (Reason: " + reason + ")" : ""));
            }
            
            return cancelled;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error cancelling booking: " + bookingReference, e);
            throw new RuntimeException("Failed to cancel booking", e);
        }
    }
    
    /**
     * Complete a booking with validation
     * 
     * Requirements: 4.2
     * 
     * @param bookingReference the booking reference to complete
     * @return true if completion was successful, false otherwise
     * @throws IllegalArgumentException if reference is null or empty
     */
    public boolean completeBooking(String bookingReference) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking == null) {
                LOGGER.warning("Cannot complete booking - not found: " + bookingReference);
                return false;
            }
            
            if (!booking.canBeCompleted()) {
                LOGGER.warning("Cannot complete booking - not eligible: " + bookingReference);
                return false;
            }
            
            boolean completed = bookingDAO.updateStatus(booking.getId(), Booking.BookingStatus.COMPLETED);
            
            if (completed) {
                LOGGER.info("Successfully completed booking: " + bookingReference);
            }
            
            return completed;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error completing booking: " + bookingReference, e);
            throw new RuntimeException("Failed to complete booking", e);
        }
    }
    
    /**
     * Modify booking details with validation
     * 
     * Requirements: 5.4
     * 
     * @param bookingReference the booking reference to modify
     * @param newCheckInDate new check-in date (optional)
     * @param newCheckOutDate new check-out date (optional)
     * @param newRoom new room (optional)
     * @return true if modification was successful, false otherwise
     */
    public boolean modifyBooking(String bookingReference, Date newCheckInDate, Date newCheckOutDate, Room newRoom) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking == null) {
                LOGGER.warning("Cannot modify booking - not found: " + bookingReference);
                return false;
            }
            
            String restrictionReason = booking.getModificationRestrictionReason();
            if (restrictionReason != null) {
                LOGGER.warning("Cannot modify booking - " + restrictionReason + ": " + bookingReference);
                return false;
            }
            
            // Validate new dates if provided
            if (newCheckInDate != null && newCheckOutDate != null) {
                if (!newCheckOutDate.after(newCheckInDate)) {
                    throw new IllegalArgumentException("Check-out date must be after check-in date");
                }
                
                // Check if new dates are in the future
                Date today = new Date();
                if (newCheckInDate.before(today)) {
                    throw new IllegalArgumentException("Check-in date cannot be in the past");
                }
            }
            
            // Update booking details
            boolean modified = false;
            
            if (newCheckInDate != null) {
                booking.setCheckInDate(newCheckInDate);
                modified = true;
            }
            
            if (newCheckOutDate != null) {
                booking.setCheckOutDate(newCheckOutDate);
                modified = true;
            }
            
            if (newRoom != null) {
                // Verify new room availability
                Date checkIn = newCheckInDate != null ? newCheckInDate : booking.getCheckInDate();
                Date checkOut = newCheckOutDate != null ? newCheckOutDate : booking.getCheckOutDate();
                
                if (!verifyRoomAvailability(newRoom, checkIn, checkOut)) {
                    throw new IllegalArgumentException("New room is not available for the specified dates");
                }
                
                booking.setRoom(newRoom);
                modified = true;
            }
            
            if (modified) {
                // Recalculate total price
                booking.setTotalPrice(calculateBookingPrice(booking.getRoom(), 
                                                          booking.getCheckInDate(), 
                                                          booking.getCheckOutDate()));
                
                // Update in database
                Booking updatedBooking = bookingDAO.update(booking);
                
                LOGGER.info("Successfully modified booking: " + bookingReference);
                return updatedBooking != null;
            }
            
            return false; // No changes made
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error modifying booking: " + bookingReference, e);
            throw new RuntimeException("Failed to modify booking", e);
        }
    }
    
    /**
     * Get booking history and status information
     * 
     * Requirements: 4.4
     * 
     * @param bookingReference the booking reference
     * @return booking with status history or null if not found
     */
    public Booking getBookingWithHistory(String bookingReference) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference cannot be null or empty");
        }
        
        try {
            Booking booking = bookingDAO.findByReference(bookingReference);
            
            if (booking != null) {
                LOGGER.fine("Retrieved booking with history: " + bookingReference);
            } else {
                LOGGER.warning("No booking found with reference: " + bookingReference);
            }
            
            return booking;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving booking history: " + bookingReference, e);
            throw new RuntimeException("Failed to retrieve booking history", e);
        }
    }
    
    /**
     * Get all bookings
     * 
     * Requirements: 3.4
     * 
     * @return list of all bookings
     */
    public List<Booking> getAllBookings() {
        try {
            List<Booking> bookings = bookingDAO.findAll();
            
            LOGGER.info("Retrieved " + bookings.size() + " total bookings");
            
            return bookings;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all bookings", e);
            throw new RuntimeException("Failed to retrieve all bookings", e);
        }
    }
    
    /**
     * Find bookings by status
     * 
     * Requirements: 4.2
     * 
     * @param status the booking status to filter by
     * @return list of bookings with the specified status
     * @throws IllegalArgumentException if status is null
     */
    public List<Booking> findBookingsByStatus(Booking.BookingStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Booking status cannot be null");
        }
        
        try {
            List<Booking> bookings = bookingDAO.findByStatus(status);
            
            LOGGER.info(String.format("Found %d bookings with status: %s", bookings.size(), status));
            
            return bookings;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding bookings by status: " + status, e);
            throw new RuntimeException("Failed to find bookings by status", e);
        }
    }
    
    /**
     * Validate booking parameters
     * 
     * Requirements: 3.3, 3.4
     * 
     * @param room the room to validate
     * @param guest the guest to validate
     * @param checkInDate check-in date to validate
     * @param checkOutDate check-out date to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateBookingParameters(Room room, Guest guest, Date checkInDate, Date checkOutDate) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        
        if (!room.isValid()) {
            throw new IllegalArgumentException("Room data is invalid");
        }
        
        if (!room.isActive()) {
            throw new IllegalArgumentException("Room is not active");
        }
        
        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be null");
        }
        
        if (!guest.isValid()) {
            throw new IllegalArgumentException("Guest data is invalid");
        }
        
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
        
        LOGGER.fine("Booking parameter validation passed");
    }
}