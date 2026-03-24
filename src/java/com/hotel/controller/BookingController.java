package com.hotel.controller;

import com.hotel.entity.Booking;
import com.hotel.entity.Guest;
import com.hotel.entity.Room;
import com.hotel.service.BookingService;
import com.hotel.service.GuestService;
import com.hotel.util.ErrorHandler;
import com.hotel.util.SecurityUtil;
import com.hotel.util.SessionSecurityManager;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

/**
 * JSF Managed Bean for booking reservation process.
 * Session-scoped bean for booking state management throughout the reservation workflow.
 * Handles room selection, guest information, and booking confirmation with reference generation.
 * 
 * Requirements: 3.1, 3.5, 6.2
 * - 3.1: Update session state with room and date details when guest selects a room
 * - 3.5: Display confirmation with booking reference number when booking is successful
 * - 6.2: Maintain booking details in secure session until confirmation or timeout
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
@ManagedBean(name = "bookingController")
@SessionScoped
public class BookingController implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(BookingController.class.getName());
    
    // Booking session state properties
    private Room selectedRoom;
    private Guest guestDetails;
    private Date checkInDate;
    private Date checkOutDate;
    private int numberOfNights;
    private BigDecimal totalPrice;
    
    // Booking result properties
    private Booking confirmedBooking;
    private String bookingReference;
    private boolean bookingConfirmed;
    
    // Workflow state properties
    private boolean roomSelected;
    private boolean guestInfoComplete;
    private String currentStep;
    
    // Additional form properties
    private String specialRequests;
    private boolean agreeToTerms;
    private String existingGuestMessage;
    
    // Service dependencies
    private final BookingService bookingService;
    private final GuestService guestService;
    
    /**
     * Constructor with service initialization
     */
    public BookingController() {
        this.bookingService = new BookingService();
        this.guestService = new GuestService();
        this.guestDetails = new Guest();
        this.currentStep = "room_selection";
        this.bookingConfirmed = false;
        this.roomSelected = false;
        this.guestInfoComplete = false;
        this.agreeToTerms = false;
        
        // Initialize services
        LOGGER.fine("BookingController initialized with service layer integration");
    }
    
    /**
     * Constructor for testing with service injection
     * @param bookingService
     * @param guestService
     */
    public BookingController(BookingService bookingService, GuestService guestService) {
        this.bookingService = bookingService;
        this.guestService = guestService;
        this.guestDetails = new Guest();
        this.currentStep = "room_selection";
        this.bookingConfirmed = false;
        this.roomSelected = false;
        this.guestInfoComplete = false;
        this.agreeToTerms = false;
    }
    
    // Getters and Setters
    
    public Room getSelectedRoom() {
        return selectedRoom;
    }
    
    public void setSelectedRoom(Room selectedRoom) {
        this.selectedRoom = selectedRoom;
        this.roomSelected = (selectedRoom != null);
        // Recalculate total price when room changes
        calculateTotalPrice();
    }
    
    public Guest getGuestDetails() {
        return guestDetails;
    }
    
    public void setGuestDetails(Guest guestDetails) {
        this.guestDetails = guestDetails != null ? guestDetails : new Guest();
    }
    
    public Date getCheckInDate() {
        return checkInDate;
    }
    
    public void setCheckInDate(Date checkInDate) {
        this.checkInDate = checkInDate;
        // Recalculate nights and total price when dates change
        calculateNumberOfNights();
        calculateTotalPrice();
    }
    
    public Date getCheckOutDate() {
        return checkOutDate;
    }
    
    public void setCheckOutDate(Date checkOutDate) {
        this.checkOutDate = checkOutDate;
        // Recalculate nights and total price when dates change
        calculateNumberOfNights();
        calculateTotalPrice();
    }
    
    public int getNumberOfNights() {
        return numberOfNights;
    }
    
    public void setNumberOfNights(int numberOfNights) {
        this.numberOfNights = numberOfNights;
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public Booking getConfirmedBooking() {
        return confirmedBooking;
    }
    
    public void setConfirmedBooking(Booking confirmedBooking) {
        this.confirmedBooking = confirmedBooking;
    }
    
    public String getBookingReference() {
        return bookingReference;
    }
    
    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }
    
    public boolean isBookingConfirmed() {
        return bookingConfirmed;
    }
    
    public void setBookingConfirmed(boolean bookingConfirmed) {
        this.bookingConfirmed = bookingConfirmed;
    }
    
    public boolean isRoomSelected() {
        return roomSelected;
    }
    
    public void setRoomSelected(boolean roomSelected) {
        this.roomSelected = roomSelected;
    }
    
    public boolean isGuestInfoComplete() {
        return guestInfoComplete;
    }
    
    public void setGuestInfoComplete(boolean guestInfoComplete) {
        this.guestInfoComplete = guestInfoComplete;
    }
    
    public String getCurrentStep() {
        return currentStep;
    }
    
    public void setCurrentStep(String currentStep) {
        this.currentStep = currentStep;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public boolean isAgreeToTerms() {
        return agreeToTerms;
    }
    
    public void setAgreeToTerms(boolean agreeToTerms) {
        this.agreeToTerms = agreeToTerms;
    }
    
    public String getExistingGuestMessage() {
        return existingGuestMessage;
    }
    
    public void setExistingGuestMessage(String existingGuestMessage) {
        this.existingGuestMessage = existingGuestMessage;
    }
    
    // Business Logic Methods
    
    /**
     * Select a room for booking and update session state.
     * Implements requirement 3.1: Update session state with room and date details
     * 
     * @param room the room to select
     * @param checkIn check-in date
     * @param checkOut check-out date
     * @return navigation outcome to booking form page
     */
    public String selectRoom(Room room, Date checkIn, Date checkOut) {
        LOGGER.info(String.format("Selecting room for booking: %s, dates %s to %s", 
                   room != null ? room.getRoomNumber() : "null", checkIn, checkOut));
        
        try {
            // Validate input parameters
            if (room == null) {
                addErrorMessage("Room Selection Error", "Please select a valid room.");
                return null;
            }
            
            if (checkIn == null || checkOut == null || !checkOut.after(checkIn)) {
                addErrorMessage("Date Error", "Please provide valid check-in and check-out dates.");
                return null;
            }
            
            // Update session state (Requirement 3.1)
            this.selectedRoom = room;
            this.checkInDate = checkIn;
            this.checkOutDate = checkOut;
            this.roomSelected = true;
            this.currentStep = "guest_information";
            
            // Calculate derived values
            calculateNumberOfNights();
            calculateTotalPrice();
            
            // Verify room availability one more time
            if (!bookingService.verifyRoomAvailability(room, checkIn, checkOut)) {
                addErrorMessage("Availability Error", 
                              "Sorry, this room is no longer available for the selected dates. Please choose another room.");
                clearBookingSession();
                return "search-results";
            }
            
            addInfoMessage("Room Selected", 
                          String.format("Room %s selected for %d night%s. Please provide your information to complete the booking.", 
                                      room.getRoomNumber(), numberOfNights, numberOfNights == 1 ? "" : "s"));
            
            LOGGER.info(String.format("Room selection successful: %s for %d nights, total: %s", 
                       room.getRoomNumber(), numberOfNights, totalPrice));
            
            return "booking-form"; // Navigate to booking form page
            
        } catch (Exception e) {
            String errorMsg = "An error occurred while selecting the room. Please try again.";
            addErrorMessage("Selection Error", errorMsg);
            LOGGER.log(Level.SEVERE, "Error selecting room for booking", e);
            return null;
        }
    }
    
    /**
     * Calculate number of nights between check-in and check-out dates
     */
    public void calculateNumberOfNights() {
        if (checkInDate != null && checkOutDate != null && checkOutDate.after(checkInDate)) {
            long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
            numberOfNights = (int) (diffInMillies / (1000 * 60 * 60 * 24));
            LOGGER.fine(String.format("Calculated %d nights between %s and %s", 
                       numberOfNights, checkInDate, checkOutDate));
        } else {
            numberOfNights = 0;
        }
    }
    
    /**
     * Calculate total price for the booking
     */
    public void calculateTotalPrice() {
        if (selectedRoom != null && numberOfNights > 0) {
            try {
                totalPrice = bookingService.calculateBookingPrice(selectedRoom, checkInDate, checkOutDate);
                LOGGER.fine(String.format("Calculated total price: %s for %d nights", 
                           totalPrice, numberOfNights));
            } catch (Exception e) {
                totalPrice = BigDecimal.ZERO;
                LOGGER.log(Level.WARNING, "Error calculating total price", e);
            }
        } else {
            totalPrice = BigDecimal.ZERO;
        }
    }
    
    /**
     * Clear booking session and reset to initial state
     */
    public void clearBookingSession() {
        selectedRoom = null;
        guestDetails = new Guest();
        checkInDate = null;
        checkOutDate = null;
        numberOfNights = 0;
        totalPrice = BigDecimal.ZERO;
        confirmedBooking = null;
        bookingReference = null;
        bookingConfirmed = false;
        roomSelected = false;
        guestInfoComplete = false;
        currentStep = "room_selection";
        specialRequests = null;
        agreeToTerms = false;
        existingGuestMessage = null;
        
        LOGGER.info("Booking session cleared");
    }
    
    // Utility Methods for JSF Messages
    
    /**
     * Add error message to JSF context
     * 
     * @param summary message summary
     * @param detail message detail
     */
    private void addErrorMessage(String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail);
            context.addMessage(null, message);
        }
    }
    
    /**
     * Add info message to JSF context
     * 
     * @param summary message summary
     * @param detail message detail
     */
    private void addInfoMessage(String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, summary, detail);
            context.addMessage(null, message);
        }
    }
}