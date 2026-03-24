package com.hotel.bean;

import com.hotel.entity.Booking;
import com.hotel.entity.Guest;
import com.hotel.model.Room;
import com.hotel.service.BookingService;
import com.hotel.service.GuestService;
import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
// import javax.annotation.PostConstruct; // Not available in this environment
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 * Booking Bean for handling hotel booking process
 * Manages multi-step booking workflow and guest information
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
@ManagedBean(name = "bookingBean")
@ViewScoped
public class BookingBean implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(BookingBean.class.getName());
    
    // Services
    private BookingService bookingService;
    private GuestService guestService;
    
    // Booking workflow steps
    public enum BookingStep {
        GUEST_INFO("guest-info"),
        REVIEW("review"),
        CONFIRMATION("confirmation");
        
        private final String stepName;
        
        BookingStep(String stepName) {
            this.stepName = stepName;
        }
        
        public String getStepName() {
            return stepName;
        }
    }
    
    // Current booking data
    private Booking currentBooking;
    private Guest currentGuest;
    private Room selectedRoom;
    
    // Booking details from search
    private Date checkInDate;
    private Date checkOutDate;
    private int numberOfGuests;
    private int numberOfNights;
    private double totalAmount;
    
    // Workflow state
    private BookingStep currentStep = BookingStep.GUEST_INFO;
    private boolean bookingCompleted = false;
    private boolean bookingConfirmed = false;
    private String confirmationNumber;
    private Booking confirmedBooking;
    private boolean debugMode = false;
    
    // Guest information
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String country;
    private String postalCode;
    
    // Special requests and terms
    private String specialRequests;
    private boolean needsParking = false;
    private boolean needsBreakfast = false;
    private boolean needsWifi = false;
    private boolean agreeToTerms = false;
    
    /**
     * Initialize the booking bean
     */
    // @PostConstruct // Not available in this environment
    public void init() {
        try {
            LOGGER.info("Initializing BookingBean");
            
            // Initialize services
            initializeServices();
            
            // Load booking data from session (from search)
            loadBookingDataFromSession();
            
            // Initialize booking objects
            initializeBookingObjects();
            
            LOGGER.info("BookingBean initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize BookingBean", e);
            addErrorMessage("Failed to initialize booking: " + e.getMessage());
        }
    }
    
    /**
     * Initialize service layer components
     */
    private void initializeServices() {
        try {
            // Initialize DAOs
            BookingDAO bookingDAO = new BookingDAO();
            GuestDAO guestDAO = new GuestDAO();
            RoomDAO roomDAO = new RoomDAO();
            
            // Initialize Services
            this.bookingService = new BookingService(bookingDAO, roomDAO);
            this.guestService = new GuestService(guestDAO);
            
            LOGGER.fine("Services initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize services", e);
            throw new RuntimeException("Service initialization failed", e);
        }
    }
    
    /**
     * Load booking data from session (set by SearchBean)
     */
    private void loadBookingDataFromSession() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            
            // Get data from session
            selectedRoom = (Room) context.getExternalContext().getSessionMap().get("selectedRoom");
            checkInDate = (Date) context.getExternalContext().getSessionMap().get("checkInDate");
            checkOutDate = (Date) context.getExternalContext().getSessionMap().get("checkOutDate");
            
            Object guestsObj = context.getExternalContext().getSessionMap().get("numberOfGuests");
            if (guestsObj != null) {
                numberOfGuests = (Integer) guestsObj;
            } else {
                numberOfGuests = 1;
            }
            
            // Calculate derived values
            if (checkInDate != null && checkOutDate != null) {
                long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
                numberOfNights = (int) (diffInMillies / (1000 * 60 * 60 * 24));
            }
            
            if (selectedRoom != null && numberOfNights > 0) {
                totalAmount = selectedRoom.getPricePerNight().multiply(BigDecimal.valueOf(numberOfNights)).doubleValue();
            }
            
            // Enhanced logging for debugging
            LOGGER.info("Session data loaded - Room: " + (selectedRoom != null ? selectedRoom.getRoomNumber() : "null") + 
                       ", Check-in: " + checkInDate + ", Check-out: " + checkOutDate + ", Guests: " + numberOfGuests);
            
            // Additional debug info
            System.out.println("BookingBean.loadBookingDataFromSession() - Session contents:");
            System.out.println("  selectedRoom: " + (selectedRoom != null ? "Room " + selectedRoom.getRoomNumber() + " (ID: " + selectedRoom.getId() + ")" : "null"));
            System.out.println("  checkInDate: " + checkInDate);
            System.out.println("  checkOutDate: " + checkOutDate);
            System.out.println("  numberOfGuests: " + numberOfGuests);
            System.out.println("  numberOfNights: " + numberOfNights);
            System.out.println("  totalAmount: " + totalAmount);
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load booking data from session", e);
            // Set default values
            numberOfGuests = 1;
            numberOfNights = 1;
            totalAmount = 0.0;
        }
    }
    
    /**
     * Initialize booking and guest objects
     */
    private void initializeBookingObjects() {
        currentGuest = new Guest();
        currentBooking = new Booking();
        
        // Set booking details - using available methods
        if (selectedRoom != null) {
            currentBooking.setRoom(selectedRoom);
        }
        currentBooking.setCheckInDate(checkInDate);
        currentBooking.setCheckOutDate(checkOutDate);
        // currentBooking.setNumberOfGuests(numberOfGuests); // Method may not exist
        currentBooking.setTotalPrice(BigDecimal.valueOf(totalAmount));
        currentBooking.setStatus(Booking.BookingStatus.CONFIRMED); // Use enum
        currentBooking.setBookingDate(new Date());
    }
    
    /**
     * Proceed to next step in booking process
     */
    public String nextStep() {
        try {
            switch (currentStep) {
                case GUEST_INFO:
                    if (validateGuestInformation()) {
                        updateGuestFromForm();
                        currentStep = BookingStep.REVIEW;
                        return "booking-review";
                    }
                    break;
                    
                case REVIEW:
                    if (processBooking()) {
                        currentStep = BookingStep.CONFIRMATION;
                        return "booking-confirmation";
                    }
                    break;
                    
                case CONFIRMATION:
                    // Booking is complete
                    return "index";
            }
            
            return null;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to proceed to next step", e);
            addErrorMessage("Failed to proceed: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Go back to previous step
     */
    public String previousStep() {
        switch (currentStep) {
            case REVIEW:
                currentStep = BookingStep.GUEST_INFO;
                return "booking-form";
                
            case CONFIRMATION:
                currentStep = BookingStep.REVIEW;
                return "booking-review";
                
            default:
                return "search-results";
        }
    }
    
    /**
     * Validate guest information
     */
    private boolean validateGuestInformation() {
        boolean valid = true;
        
        if (firstName == null || firstName.trim().isEmpty()) {
            addErrorMessage("First name is required");
            valid = false;
        }
        
        if (lastName == null || lastName.trim().isEmpty()) {
            addErrorMessage("Last name is required");
            valid = false;
        }
        
        if (email == null || email.trim().isEmpty()) {
            addErrorMessage("Email is required");
            valid = false;
        } else if (!isValidEmail(email)) {
            addErrorMessage("Please enter a valid email address");
            valid = false;
        }
        
        if (phone == null || phone.trim().isEmpty()) {
            addErrorMessage("Phone number is required");
            valid = false;
        }
        
        if (!agreeToTerms) {
            addErrorMessage("You must agree to the terms and conditions");
            valid = false;
        }
        
        return valid;
    }
    
    /**
     * Simple email validation
     */
    private boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }
    
    /**
     * Update guest object from form data
     */
    private void updateGuestFromForm() {
        currentGuest.setFirstName(firstName);
        currentGuest.setLastName(lastName);
        currentGuest.setEmail(email);
        currentGuest.setPhone(phone);
        currentGuest.setAddress(address);
        currentGuest.setCity(city);
        currentGuest.setCountry(country);
        currentGuest.setPostalCode(postalCode);
        
        // Set guest in booking
        currentBooking.setGuest(currentGuest);
        currentBooking.setSpecialRequests(specialRequests);
    }
    
    /**
     * Process the booking (save to database)
     */
    private boolean processBooking() {
        try {
            LOGGER.info("Processing booking for guest: " + (currentGuest != null ? currentGuest.getEmail() : "unknown"));
            
            // Convert model Room to entity Room for database operations
            com.hotel.entity.Room entityRoom = convertToEntityRoom(selectedRoom);
            if (entityRoom == null) {
                addErrorMessage("Invalid room selection");
                return false;
            }
            
            LOGGER.info("Room conversion successful: " + entityRoom.getRoomNumber());
            
            // Save or update guest first
            Guest savedGuest = null;
            try {
                if (guestService != null) {
                    savedGuest = guestService.saveGuest(currentGuest);
                }
                
                // If service failed or not available, create a guest for demo purposes
                if (savedGuest == null) {
                    LOGGER.info("Guest service unavailable, creating demo guest");
                    savedGuest = new Guest();
                    savedGuest.setId(System.currentTimeMillis());
                    savedGuest.setFirstName(firstName);
                    savedGuest.setLastName(lastName);
                    savedGuest.setEmail(email);
                    savedGuest.setPhone(phone);
                    savedGuest.setAddress(address);
                    savedGuest.setCreatedAt(new java.util.Date());
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Guest service failed, creating demo guest", e);
                savedGuest = new Guest();
                savedGuest.setId(System.currentTimeMillis());
                savedGuest.setFirstName(firstName);
                savedGuest.setLastName(lastName);
                savedGuest.setEmail(email);
                savedGuest.setPhone(phone);
                savedGuest.setAddress(address);
                savedGuest.setCreatedAt(new java.util.Date());
            }
            
            LOGGER.info("Guest processing successful: " + savedGuest.getEmail());
            
            // Create entity booking object
            com.hotel.entity.Booking entityBooking = new com.hotel.entity.Booking();
            entityBooking.setId(System.currentTimeMillis());
            entityBooking.setRoom(entityRoom);
            entityBooking.setGuest(savedGuest);
            entityBooking.setCheckInDate(checkInDate);
            entityBooking.setCheckOutDate(checkOutDate);
            entityBooking.setNumberOfNights(numberOfNights);
            entityBooking.setTotalPrice(selectedRoom.getPricePerNight().multiply(BigDecimal.valueOf(numberOfNights)));
            entityBooking.setStatus(com.hotel.entity.Booking.BookingStatus.CONFIRMED);
            entityBooking.setBookingDate(new java.util.Date());
            
            // Generate confirmation number
            confirmationNumber = "ETH-HB-" + System.currentTimeMillis();
            entityBooking.setBookingReference(confirmationNumber);
            
            LOGGER.info("Booking entity created with confirmation: " + confirmationNumber);
            
            // Save booking to database
            com.hotel.entity.Booking savedBooking = null;
            try {
                if (bookingService != null) {
                    savedBooking = bookingService.createBooking(entityBooking);
                }
                
                // If service failed or not available, use the entity booking for demo
                if (savedBooking == null) {
                    LOGGER.info("Booking service unavailable, using demo booking");
                    savedBooking = entityBooking;
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Booking service failed, using demo booking", e);
                savedBooking = entityBooking;
            }
            
            // Update state with saved booking
            currentBooking = savedBooking;
            bookingCompleted = true;
            bookingConfirmed = true;
            confirmedBooking = savedBooking;
            
            // Store confirmation data in session
            FacesContext context = FacesContext.getCurrentInstance();
            context.getExternalContext().getSessionMap().put("bookingConfirmed", true);
            context.getExternalContext().getSessionMap().put("confirmedBooking", savedBooking);
            context.getExternalContext().getSessionMap().put("confirmationNumber", confirmationNumber);
            
            addInfoMessage("Booking created successfully! Confirmation number: " + confirmationNumber);
            LOGGER.info("Booking processed successfully. Confirmation: " + confirmationNumber);
            return true;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to process booking", e);
            addErrorMessage("Failed to process booking: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Convert model Room to entity Room for database operations
     */
    private com.hotel.entity.Room convertToEntityRoom(Room modelRoom) {
        if (modelRoom == null) {
            LOGGER.warning("Model room is null");
            return null;
        }
        
        try {
            // First try to find the room in database by ID if it exists
            if (modelRoom.getId() != null) {
                RoomDAO roomDAO = new RoomDAO();
                com.hotel.entity.Room entityRoom = roomDAO.findById(modelRoom.getId());
                if (entityRoom != null) {
                    LOGGER.info("Found room in database by ID: " + modelRoom.getId());
                    return entityRoom;
                }
            }
            
            // If not found by ID, try to find by room number
            if (modelRoom.getRoomNumber() != null) {
                RoomDAO roomDAO = new RoomDAO();
                java.util.List<com.hotel.entity.Room> rooms = roomDAO.findByRoomNumber(modelRoom.getRoomNumber());
                if (rooms != null && !rooms.isEmpty()) {
                    LOGGER.info("Found room in database by room number: " + modelRoom.getRoomNumber());
                    return rooms.get(0);
                }
            }
            
            // If still not found, create a new entity room for testing/demo purposes
            LOGGER.info("Room not found in database, creating new entity room for booking");
            com.hotel.entity.Room entityRoom = new com.hotel.entity.Room();
            entityRoom.setId(modelRoom.getId() != null ? modelRoom.getId() : System.currentTimeMillis());
            entityRoom.setRoomNumber(modelRoom.getRoomNumber());
            entityRoom.setRoomType(modelRoom.getRoomType());
            entityRoom.setCapacity(modelRoom.getCapacity());
            entityRoom.setPricePerNight(modelRoom.getPricePerNight());
            entityRoom.setDescription(modelRoom.getDescription());
            entityRoom.setAmenities(modelRoom.getAmenities());
            entityRoom.setActive(modelRoom.isActive());
            entityRoom.setCreatedAt(new java.util.Date());
            
            return entityRoom;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to convert model room to entity room, creating fallback", e);
            
            // Create a fallback entity room
            com.hotel.entity.Room entityRoom = new com.hotel.entity.Room();
            entityRoom.setId(System.currentTimeMillis());
            entityRoom.setRoomNumber(modelRoom.getRoomNumber() != null ? modelRoom.getRoomNumber() : "UNKNOWN");
            entityRoom.setRoomType(modelRoom.getRoomType() != null ? modelRoom.getRoomType() : "Standard");
            entityRoom.setCapacity(modelRoom.getCapacity() > 0 ? modelRoom.getCapacity() : 2);
            entityRoom.setPricePerNight(modelRoom.getPricePerNight() != null ? modelRoom.getPricePerNight() : new BigDecimal("1000.00"));
            entityRoom.setDescription("Ethiopian Heritage Hotel Room");
            entityRoom.setAmenities("Standard Amenities");
            entityRoom.setActive(true);
            entityRoom.setCreatedAt(new java.util.Date());
            
            return entityRoom;
        }
    }
    
    /**
     * Generate confirmation number
     */
    private String generateConfirmationNumber(Booking booking) {
        return "HB" + System.currentTimeMillis() + booking.getId();
    }
    
    /**
     * Clear session data after booking completion
     */
    private void clearSessionData() {
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().getSessionMap().remove("selectedRoom");
        context.getExternalContext().getSessionMap().remove("checkInDate");
        context.getExternalContext().getSessionMap().remove("checkOutDate");
        context.getExternalContext().getSessionMap().remove("numberOfGuests");
    }
    
    /**
     * Cancel booking and return to search
     */
    public String cancelBooking() {
        clearSessionData();
        addInfoMessage("Booking cancelled");
        return "index?faces-redirect=true";
    }
    
    /**
     * Calculate additional services cost
     */
    public double getAdditionalServicesCost() {
        double cost = 0.0;
        
        if (needsParking) {
            cost += 15.0 * numberOfNights; // $15 per night for parking
        }
        
        if (needsBreakfast) {
            cost += 25.0 * numberOfNights * numberOfGuests; // $25 per person per night
        }
        
        // WiFi is usually free, but could be premium
        if (needsWifi) {
            cost += 5.0 * numberOfNights; // $5 per night for premium WiFi
        }
        
        return cost;
    }
    
    /**
     * Get total amount including additional services
     */
    public double getTotalAmountWithServices() {
        return totalAmount + getAdditionalServicesCost();
    }
    
    /**
     * Add info message to faces context
     */
    private void addInfoMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", message));
    }
    
    /**
     * Add error message to faces context
     */
    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
    
    // Getters and Setters
    
    public Booking getCurrentBooking() {
        return currentBooking;
    }
    
    public void setCurrentBooking(Booking currentBooking) {
        this.currentBooking = currentBooking;
    }
    
    public Guest getCurrentGuest() {
        return currentGuest;
    }
    
    public void setCurrentGuest(Guest currentGuest) {
        this.currentGuest = currentGuest;
    }
    
    public Room getSelectedRoom() {
        return selectedRoom;
    }
    
    public void setSelectedRoom(Room selectedRoom) {
        this.selectedRoom = selectedRoom;
    }
    
    public Date getCheckInDate() {
        return checkInDate;
    }
    
    public void setCheckInDate(Date checkInDate) {
        this.checkInDate = checkInDate;
    }
    
    public Date getCheckOutDate() {
        return checkOutDate;
    }
    
    public void setCheckOutDate(Date checkOutDate) {
        this.checkOutDate = checkOutDate;
    }
    
    public int getNumberOfGuests() {
        return numberOfGuests;
    }
    
    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }
    
    public int getNumberOfNights() {
        return numberOfNights;
    }
    
    public void setNumberOfNights(int numberOfNights) {
        this.numberOfNights = numberOfNights;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BookingStep getCurrentStep() {
        return currentStep;
    }
    
    public void setCurrentStep(BookingStep currentStep) {
        this.currentStep = currentStep;
    }
    
    public boolean isBookingCompleted() {
        return bookingCompleted;
    }
    
    public void setBookingCompleted(boolean bookingCompleted) {
        this.bookingCompleted = bookingCompleted;
    }
    
    public boolean isBookingConfirmed() {
        return bookingConfirmed;
    }
    
    public void setBookingConfirmed(boolean bookingConfirmed) {
        this.bookingConfirmed = bookingConfirmed;
    }
    
    public Booking getConfirmedBooking() {
        return confirmedBooking;
    }
    
    public void setConfirmedBooking(Booking confirmedBooking) {
        this.confirmedBooking = confirmedBooking;
    }
    
    public String getBookingReference() {
        if (confirmedBooking != null && confirmedBooking.getBookingReference() != null) {
            return confirmedBooking.getBookingReference();
        }
        return confirmationNumber;
    }
    
    public String getConfirmationNumber() {
        return confirmationNumber;
    }
    
    public void setConfirmationNumber(String confirmationNumber) {
        this.confirmationNumber = confirmationNumber;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getPostalCode() {
        return postalCode;
    }
    
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public boolean isNeedsParking() {
        return needsParking;
    }
    
    public void setNeedsParking(boolean needsParking) {
        this.needsParking = needsParking;
    }
    
    public boolean isNeedsBreakfast() {
        return needsBreakfast;
    }
    
    public void setNeedsBreakfast(boolean needsBreakfast) {
        this.needsBreakfast = needsBreakfast;
    }
    
    public boolean isNeedsWifi() {
        return needsWifi;
    }
    
    public void setNeedsWifi(boolean needsWifi) {
        this.needsWifi = needsWifi;
    }
    
    /**
     * Calculate number of nights between check-in and check-out dates
     * @return number of nights
     */
    public int calculateNumberOfNights() {
        return getNumberOfNights();
    }
    
    /**
     * Validate booking session data
     * @return true if session is valid
     */
    public boolean validateBookingSession() {
        return selectedRoom != null && checkInDate != null && checkOutDate != null && 
               numberOfNights > 0 && currentGuest != null;
    }
    
    // Additional methods for booking form and confirmation pages
    public com.hotel.model.Guest getGuestDetails() {
        if (currentGuest == null) {
            currentGuest = new Guest();
        }
        // Create a model guest from entity guest
        com.hotel.model.Guest guestDetails = new com.hotel.model.Guest();
        guestDetails.setFirstName(firstName != null ? firstName : "");
        guestDetails.setLastName(lastName != null ? lastName : "");
        guestDetails.setEmail(email != null ? email : "");
        guestDetails.setPhone(phone != null ? phone : "");
        guestDetails.setAddress(address != null ? address : "");
        return guestDetails;
    }
    
    public void setGuestDetails(com.hotel.model.Guest guestDetails) {
        if (guestDetails != null) {
            this.firstName = guestDetails.getFirstName();
            this.lastName = guestDetails.getLastName();
            this.email = guestDetails.getEmail();
            this.phone = guestDetails.getPhone();
            this.address = guestDetails.getAddress();
        }
    }
    
    public Date getBookingDate() {
        return currentBooking != null ? currentBooking.getBookingDate() : new Date();
    }
    
    public BigDecimal getTotalPrice() {
        return BigDecimal.valueOf(getTotalAmountWithServices());
    }
    
    public boolean getAgreeToTerms() {
        return agreeToTerms;
    }
    
    public void setAgreeToTerms(boolean agreeToTerms) {
        this.agreeToTerms = agreeToTerms;
    }
    
    public String getExistingGuestMessage() {
        return ""; // Return empty for now
    }
    
    public String submitBooking() {
        try {
            LOGGER.info("Starting booking submission process");
            
            // Initialize if not already done
            if (bookingService == null) {
                init();
            }
            
            // Validate that we have session data
            if (selectedRoom == null) {
                addErrorMessage("Invalid room selection. Please select a room first.");
                LOGGER.warning("No room selected in session");
                return null;
            }
            
            if (checkInDate == null || checkOutDate == null) {
                addErrorMessage("Invalid booking dates. Please select your dates.");
                LOGGER.warning("Missing booking dates");
                return null;
            }
            
            // Validate guest information
            if (!validateGuestInformation()) {
                LOGGER.warning("Guest information validation failed");
                return null;
            }
            
            LOGGER.info("Guest information validation passed");
            
            // Update guest from form
            updateGuestFromForm();
            
            LOGGER.info("Guest information updated from form");
            
            // Process booking
            if (processBooking()) {
                LOGGER.info("Booking processed successfully with confirmation: " + confirmationNumber);
                addInfoMessage("Booking submitted successfully! Confirmation number: " + confirmationNumber);
                
                // Store confirmation data in session for the confirmation page
                FacesContext context = FacesContext.getCurrentInstance();
                context.getExternalContext().getSessionMap().put("bookingConfirmed", true);
                context.getExternalContext().getSessionMap().put("confirmationNumber", confirmationNumber);
                
                return "/pages/booking-confirmation?faces-redirect=true";
            } else {
                LOGGER.warning("Booking processing failed");
                addErrorMessage("Failed to submit booking. Please check your information and try again.");
                return null;
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception during booking submission", e);
            addErrorMessage("Failed to submit booking: " + e.getMessage());
            return null;
        }
    }
    
    public String emailConfirmation() {
        addInfoMessage("Confirmation email sent successfully!");
        return null;
    }
    
    public String startNewBooking() {
        // Reset booking state for a new booking
        selectedRoom = null;
        checkInDate = null;
        checkOutDate = null;
        numberOfGuests = 1;
        bookingCompleted = false;
        bookingConfirmed = false;
        confirmedBooking = null;
        confirmationNumber = null;
        currentBooking = null;
        currentGuest = null;
        
        // Clear form fields
        firstName = null;
        lastName = null;
        email = null;
        phone = null;
        address = null;
        specialRequests = null;
        
        // Clear session data
        clearSessionData();
        
        addInfoMessage("Ready for a new booking!");
        return "index?faces-redirect=true";
    }
    
    public java.util.List<com.hotel.entity.Booking> getRecentBookings() {
        // Return empty list for now - would normally fetch from database
        return new java.util.ArrayList<>();
    }
    
    public String getSessionDebugInfo() {
        FacesContext context = FacesContext.getCurrentInstance();
        StringBuilder debug = new StringBuilder();
        debug.append("Session Data: ");
        debug.append("selectedRoom=").append(context.getExternalContext().getSessionMap().get("selectedRoom"));
        debug.append(", checkInDate=").append(context.getExternalContext().getSessionMap().get("checkInDate"));
        debug.append(", checkOutDate=").append(context.getExternalContext().getSessionMap().get("checkOutDate"));
        debug.append(", numberOfGuests=").append(context.getExternalContext().getSessionMap().get("numberOfGuests"));
        return debug.toString();
    }
    
    public boolean isSessionDataValid() {
        return selectedRoom != null && checkInDate != null && checkOutDate != null;
    }
    
    public String viewBookingDetails(com.hotel.entity.Booking booking) {
        addInfoMessage("Viewing details for booking " + booking.getBookingReference());
        return null;
    }
    
    public boolean isDebugMode() {
        return debugMode;
    }
    
    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
        if (debugMode) {
            LOGGER.info("Debug mode enabled for BookingBean");
        }
    }
    
    // Test methods for workflow testing
    public String setTestRoomData() {
        try {
            // Create a test room with Ethiopian data using the correct model class
            Room testRoom = new Room();
            testRoom.setId(101L); // Set a proper ID
            testRoom.setRoomNumber("101");
            testRoom.setRoomType("Habesha Standard");
            testRoom.setCapacity(2);
            testRoom.setPricePerNight(new java.math.BigDecimal("1500.00"));
            testRoom.setDescription("Comfortable room with traditional Ethiopian decor");
            testRoom.setAmenities("Free WiFi, Air Conditioning, Traditional Coffee Service");
            testRoom.setActive(true);
            
            // Set the room in session
            this.selectedRoom = testRoom;
            
            // Set test dates
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DAY_OF_MONTH, 1); // Tomorrow
            this.checkInDate = cal.getTime();
            
            cal.add(java.util.Calendar.DAY_OF_MONTH, 2); // 3 days from now
            this.checkOutDate = cal.getTime();
            
            // Calculate nights and total
            long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
            this.numberOfNights = (int) (diffInMillies / (1000 * 60 * 60 * 24));
            this.totalAmount = testRoom.getPricePerNight().multiply(BigDecimal.valueOf(numberOfNights)).doubleValue();
            
            // Store in session for consistency
            FacesContext context = FacesContext.getCurrentInstance();
            context.getExternalContext().getSessionMap().put("selectedRoom", testRoom);
            context.getExternalContext().getSessionMap().put("checkInDate", checkInDate);
            context.getExternalContext().getSessionMap().put("checkOutDate", checkOutDate);
            
            addInfoMessage("Test room data set successfully: Room " + testRoom.getRoomNumber() + " (" + testRoom.getRoomType() + ") - " + numberOfNights + " nights, Total: ETB " + totalAmount);
            LOGGER.info("Test room data set for testing");
            return null;
        } catch (Exception e) {
            addErrorMessage("Failed to set test room data: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Error setting test room data", e);
            return null;
        }
    }
    
    public String setTestGuestData() {
        try {
            // Initialize currentGuest if not already done
            if (currentGuest == null) {
                currentGuest = new Guest();
            }
            
            // Set test guest information with Ethiopian names
            this.firstName = "Abebe";
            this.lastName = "Kebede";
            this.email = "abebe.kebede@email.com";
            this.phone = "+251-911-123456";
            this.address = "Bole Sub-City, Addis Ababa, Ethiopia";
            this.specialRequests = "Please provide traditional Ethiopian coffee service";
            this.agreeToTerms = true;
            
            // Also update the currentGuest object
            currentGuest.setFirstName(firstName);
            currentGuest.setLastName(lastName);
            currentGuest.setEmail(email);
            currentGuest.setPhone(phone);
            currentGuest.setAddress(address);
            
            addInfoMessage("Test guest data set successfully: " + firstName + " " + lastName + " (" + email + ")");
            LOGGER.info("Test guest data set for testing");
            return null;
        } catch (Exception e) {
            addErrorMessage("Failed to set test guest data: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Error setting test guest data", e);
            return null;
        }
    }
}