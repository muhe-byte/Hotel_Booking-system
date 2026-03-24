package com.hotel.controller;

import com.hotel.entity.Room;
import com.hotel.service.RoomService;
import com.hotel.util.ErrorHandler;
import com.hotel.util.SecurityUtil;
import com.hotel.util.SessionSecurityManager;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

/**
 * JSF Managed Bean for room search functionality.
 * Request-scoped bean for search operations with date validation and night calculation.
 * Includes room type selection and search result handling.
 * 
 * Requirements: 1.1, 1.2, 1.3, 1.4, 2.3
 * - 1.1: Accept valid future dates for check-in
 * - 1.2: Ensure check-out date is after check-in date
 * - 1.3: Display clear validation messages for invalid date combinations
 * - 1.4: Calculate and display number of nights for valid dates
 * - 2.3: Display appropriate message when no rooms are available
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
@ManagedBean(name = "searchController")
@RequestScoped
public class SearchController implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(SearchController.class.getName());
    
    // Search criteria properties
    private Date checkInDate;
    private Date checkOutDate;
    private String roomType;
    private int numberOfNights;
    
    // Search results
    private List<Room> availableRooms;
    private List<Room> filteredRooms;
    private boolean searchPerformed;
    private String searchMessage;
    
    // Filtering and sorting properties
    private String sortBy = "price_asc";
    private BigDecimal maxPriceFilter;
    private Room selectedRoom;
    
    // Service dependencies
    private final RoomService roomService;
    
    /**
     * Constructor with service initialization
     */
    public SearchController() {
        this.roomService = new RoomService();
        this.availableRooms = new ArrayList<>();
        this.filteredRooms = new ArrayList<>();
        this.searchPerformed = false;
        this.numberOfNights = 0;
        this.sortBy = "price_asc";
        
        // Initialize services
        try {
            // Services initialized
            LOGGER.fine("SearchController initialized successfully");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Database connection verification failed during SearchController initialization", e);
        }
        
        LOGGER.fine("SearchController initialized with service layer integration");
    }
    
    /**
     * Constructor for testing with service injection
     * @param roomService
     */
    public SearchController(RoomService roomService) {
        this.roomService = roomService;
        this.availableRooms = new ArrayList<>();
        this.filteredRooms = new ArrayList<>();
        this.searchPerformed = false;
        this.numberOfNights = 0;
        this.sortBy = "price_asc";
    }
    
    // Getters and Setters
    
    public Date getCheckInDate() {
        return checkInDate;
    }
    
    public void setCheckInDate(Date checkInDate) {
        this.checkInDate = checkInDate;
        // Recalculate nights when check-in date changes
        calculateNumberOfNights();
    }
    
    public Date getCheckOutDate() {
        return checkOutDate;
    }
    
    public void setCheckOutDate(Date checkOutDate) {
        this.checkOutDate = checkOutDate;
        // Recalculate nights when check-out date changes
        calculateNumberOfNights();
    }
    
    public String getRoomType() {
        return roomType;
    }
    
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }
    
    public int getNumberOfNights() {
        return numberOfNights;
    }
    
    public void setNumberOfNights(int numberOfNights) {
        this.numberOfNights = numberOfNights;
    }
    
    public List<Room> getAvailableRooms() {
        return availableRooms;
    }
    
    public void setAvailableRooms(List<Room> availableRooms) {
        this.availableRooms = availableRooms != null ? availableRooms : new ArrayList<>();
        // Update filtered rooms when available rooms change
        updateFilteredRooms();
    }
    
    public List<Room> getFilteredRooms() {
        if (filteredRooms == null) {
            updateFilteredRooms();
        }
        return filteredRooms;
    }
    
    public void setFilteredRooms(List<Room> filteredRooms) {
        this.filteredRooms = filteredRooms;
    }
    
    public String getSortBy() {
        return sortBy;
    }
    
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
    
    public BigDecimal getMaxPriceFilter() {
        return maxPriceFilter;
    }
    
    public void setMaxPriceFilter(BigDecimal maxPriceFilter) {
        this.maxPriceFilter = maxPriceFilter;
    }
    
    public Room getSelectedRoom() {
        return selectedRoom;
    }
    
    public void setSelectedRoom(Room selectedRoom) {
        this.selectedRoom = selectedRoom;
    }
    
    public boolean isSearchPerformed() {
        return searchPerformed;
    }
    
    public void setSearchPerformed(boolean searchPerformed) {
        this.searchPerformed = searchPerformed;
    }
    
    public String getSearchMessage() {
        return searchMessage;
    }
    
    public void setSearchMessage(String searchMessage) {
        this.searchMessage = searchMessage;
    }
    
    // Business Logic Methods
    
    /**
     * Perform room availability search with comprehensive validation and error handling.
     * Implements requirements 1.1, 1.2, 1.3, 1.4, 2.3
     * 
     * @return navigation outcome (null to stay on same page)
     */
    public String searchAvailableRooms() {
        LOGGER.info(String.format("Performing room search: checkIn=%s, checkOut=%s, roomType=%s", 
                   checkInDate, checkOutDate, roomType));
        
        try {
            // Validate session security first
            if (!SessionSecurityManager.isCurrentSessionValid()) {
                return SessionSecurityManager.handleSessionTimeout();
            }
            
            // Clear previous results
            clearSearchResults();
            
            // Validate and sanitize input
            if (!validateAndSanitizeInput()) {
                return null; // Stay on current page with validation messages
            }
            
            // Validate search criteria (Requirements 1.1, 1.2, 1.3)
            if (!validateSearchCriteria()) {
                return null; // Stay on current page with validation messages
            }
            
            // Calculate number of nights (Requirement 1.4)
            calculateNumberOfNights();
            
            // Perform the search with error handling
            availableRooms = roomService.findAvailableRooms(checkInDate, checkOutDate, 
                                                           roomType != null && !roomType.trim().isEmpty() ? roomType : null);
            
            searchPerformed = true;
            
            // Handle search results (Requirement 2.3)
            if (availableRooms.isEmpty()) {
                String dateRange = String.format("%tB %<te, %<tY to %tB %<te, %<tY", checkInDate, checkOutDate);
                String errorMessage = ErrorHandler.getRoomAvailabilityErrorMessage(dateRange, roomType);
                searchMessage = errorMessage;
                addInfoMessage("No Rooms Available", errorMessage);
                LOGGER.info("No rooms found for search criteria");
            } else {
                searchMessage = String.format("Found %d available room%s for %d night%s", 
                               availableRooms.size(), 
                               availableRooms.size() == 1 ? "" : "s",
                               numberOfNights,
                               numberOfNights == 1 ? "" : "s");
                addInfoMessage("Search Results", searchMessage);
                LOGGER.info(String.format("Found %d available rooms", availableRooms.size()));
            }
            
            // Extend session timeout for active user
            SessionSecurityManager.extendSessionTimeout();
            
            return null; // Stay on current page to show results
            
        } catch (IllegalArgumentException e) {
            // Handle validation errors from service layer
            ErrorHandler.handleValidationError("search_criteria", e.getMessage(), 
                "Please check your date selection and room type preferences.");
            return null;
            
        } catch (Exception e) {
            // Handle unexpected errors
            ErrorHandler.handleSystemError("room_search", e);
            return null;
        }
    }
    
    /**
     * Validate and sanitize user input for security
     * 
     * @return true if input is valid and sanitized, false otherwise
     */
    private boolean validateAndSanitizeInput() {
        boolean isValid = true;
        
        // Sanitize room type input
        if (roomType != null) {
            // Check for XSS and SQL injection
            if (SecurityUtil.containsXssPatterns(roomType) || !SecurityUtil.isSqlInjectionSafe(roomType)) {
                addErrorMessage("Security Error", "Invalid room type selection detected.");
                SecurityUtil.logSecurityEvent("XSS/SQL Injection Attempt", 
                    "Room type field: " + roomType);
                isValid = false;
            } else {
                // Sanitize for display
                roomType = SecurityUtil.sanitizeForDisplay(roomType);
            }
        }
        
        // Validate dates are not null (basic check)
        if (checkInDate == null || checkOutDate == null) {
            addErrorMessage("Input Error", "Please select valid check-in and check-out dates.");
            isValid = false;
        }
        
        return isValid;
    }
    
    /**
     * Validate search criteria according to requirements 1.1, 1.2, 1.3 with enhanced error handling
     * 
     * @return true if validation passes, false otherwise
     */
    public boolean validateSearchCriteria() {
        boolean isValid = true;
        
        // Requirement 1.1: Accept valid future dates for check-in
        if (checkInDate == null) {
            ErrorHandler.handleValidationError("check_in_date", "Please select a check-in date.", 
                "Choose a date from today onwards.");
            isValid = false;
        } else {
            Date today = new Date();
            Date todayStart = new Date(today.getYear(), today.getMonth(), today.getDate());
            
            if (checkInDate.before(todayStart)) {
                ErrorHandler.handleValidationError("check_in_date", "Check-in date cannot be in the past.", 
                    "Please select today's date or a future date.");
                isValid = false;
            }
        }
        
        // Requirement 1.2: Ensure check-out date is after check-in date
        if (checkOutDate == null) {
            ErrorHandler.handleValidationError("check_out_date", "Please select a check-out date.", 
                "Choose a date after your check-in date.");
            isValid = false;
        } else if (checkInDate != null && !checkOutDate.after(checkInDate)) {
            String dateError = ErrorHandler.getDateValidationErrorMessage(
                checkInDate != null ? checkInDate.toString() : null,
                checkOutDate.toString()
            );
            ErrorHandler.handleValidationError("check_out_date", dateError, 
                "Check-out must be at least one day after check-in.");
            isValid = false;
        }
        
        // Additional validation: reasonable date range
        if (checkInDate != null && checkOutDate != null && checkOutDate.after(checkInDate)) {
            long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
            int nights = (int) (diffInMillies / (1000 * 60 * 60 * 24));
            
            if (nights > 365) {
                ErrorHandler.handleValidationError("date_range", "Stay duration cannot exceed 365 nights.", 
                    "Please select a shorter stay period.");
                isValid = false;
            }
        }
        
        LOGGER.fine("Search criteria validation result: " + isValid);
        return isValid;
    }
    
    /**
     * Calculate number of nights between check-in and check-out dates.
     * Implements requirement 1.4: Calculate and display number of nights
     */
    public void calculateNumberOfNights() {
        if (checkInDate != null && checkOutDate != null && checkOutDate.after(checkInDate)) {
            numberOfNights = roomService.calculateNumberOfNights(checkInDate, checkOutDate);
            LOGGER.fine(String.format("Calculated %d nights between %s and %s", 
                       numberOfNights, checkInDate, checkOutDate));
        } else {
            numberOfNights = 0;
        }
    }
    
    /**
     * Clear search results and reset search state
     */
    public void clearSearchResults() {
        availableRooms.clear();
        filteredRooms = new ArrayList<>();
        searchPerformed = false;
        searchMessage = null;
        selectedRoom = null;
        LOGGER.fine("Search results cleared");
    }
    
    /**
     * Update filtered and sorted rooms list
     */
    private void updateFilteredRooms() {
        if (availableRooms == null) {
            filteredRooms = new ArrayList<>();
            return;
        }
        
        // Start with all available rooms
        filteredRooms = new ArrayList<>(availableRooms);
        
        // Apply price filter if set
        if (maxPriceFilter != null && maxPriceFilter.compareTo(BigDecimal.ZERO) > 0) {
            filteredRooms = filteredRooms.stream()
                .filter(room -> room.getPricePerNight().compareTo(maxPriceFilter) <= 0)
                .collect(Collectors.toList());
        }
        
        // Apply sorting
        if (sortBy != null) {
            switch (sortBy) {
                case "price_asc":
                    filteredRooms.sort((r1, r2) -> r1.getPricePerNight().compareTo(r2.getPricePerNight()));
                    break;
                case "price_desc":
                    filteredRooms.sort((r1, r2) -> r2.getPricePerNight().compareTo(r1.getPricePerNight()));
                    break;
                case "room_number":
                    filteredRooms.sort((r1, r2) -> r1.getRoomNumber().compareTo(r2.getRoomNumber()));
                    break;
                case "room_type":
                    filteredRooms.sort((r1, r2) -> r1.getRoomType().compareTo(r2.getRoomType()));
                    break;
                case "capacity":
                    filteredRooms.sort((r1, r2) -> Integer.compare(r1.getCapacity(), r2.getCapacity()));
                    break;
                default:
                    // Default to price ascending
                    filteredRooms.sort((r1, r2) -> r1.getPricePerNight().compareTo(r2.getPricePerNight()));
                    break;
            }
        }
        
        LOGGER.fine(String.format("Filtered rooms updated: %d rooms after filtering and sorting", 
                   filteredRooms.size()));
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