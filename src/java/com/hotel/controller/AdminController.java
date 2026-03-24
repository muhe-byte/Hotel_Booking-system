package com.hotel.controller;

import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.service.BookingService;
import com.hotel.service.RoomService;
import com.hotel.util.ErrorHandler;
import com.hotel.util.SecurityUtil;
import com.hotel.util.SessionSecurityManager;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

/**
 * JSF Managed Bean for administrative functions.
 * Session-scoped bean for admin operations including booking management and reporting.
 * Provides booking filtering, management functionality, and booking statistics.
 * 
 * Requirements: 5.2, 5.3, 5.4, 5.5
 * - 5.2: Allow filtering by date range and room number
 * - 5.3: Show guest information, room details, dates, and payment status
 * - 5.4: Allow authorized changes with proper validation
 * - 5.5: Provide booking statistics and occupancy reports
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
@ManagedBean(name = "adminController")
@SessionScoped
public class AdminController implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());
    
    // Filter properties for booking management
    private List<Booking> allBookings;
    private List<Booking> filteredBookings;
    private Date filterStartDate;
    private Date filterEndDate;
    private String filterRoomNumber;
    private Booking.BookingStatus filterStatus;
    private String filterGuestName;
    private String filterBookingReference;
    
    // Statistics and reporting properties
    private Map<String, Object> bookingStatistics;
    private boolean statisticsLoaded;
    
    // Selected booking for modification
    private Booking selectedBooking;
    private boolean showModificationDialog;
    
    // Service dependencies
    private final BookingService bookingService;
    private final RoomService roomService;
    
    /**
     * Constructor with service initialization
     */
    public AdminController() {
        this.bookingService = new BookingService();
        this.roomService = new RoomService();
        this.allBookings = new ArrayList<>();
        this.filteredBookings = new ArrayList<>();
        this.bookingStatistics = new HashMap<>();
        this.statisticsLoaded = false;
        this.showModificationDialog = false;
        
        // Initialize services
        try {
            // Load initial data for admin dashboard
            loadBookings();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Database connection verification failed during AdminController initialization", e);
        }
        
        LOGGER.fine("AdminController initialized with service layer integration");
    }
    
    /**
     * Constructor for testing with service injection
     * @param bookingService
     * @param roomService
     */
    public AdminController(BookingService bookingService, RoomService roomService) {
        this.bookingService = bookingService;
        this.roomService = roomService;
        this.allBookings = new ArrayList<>();
        this.filteredBookings = new ArrayList<>();
        this.bookingStatistics = new HashMap<>();
        this.statisticsLoaded = false;
        this.showModificationDialog = false;
    }
    
    // Getters and Setters
    
    public List<Booking> getAllBookings() {
        return allBookings;
    }
    
    public void setAllBookings(List<Booking> allBookings) {
        this.allBookings = allBookings != null ? allBookings : new ArrayList<>();
    }
    
    public List<Booking> getFilteredBookings() {
        return filteredBookings;
    }
    
    public void setFilteredBookings(List<Booking> filteredBookings) {
        this.filteredBookings = filteredBookings != null ? filteredBookings : new ArrayList<>();
    }
    
    public Date getFilterStartDate() {
        return filterStartDate;
    }
    
    public void setFilterStartDate(Date filterStartDate) {
        this.filterStartDate = filterStartDate;
    }
    
    public Date getFilterEndDate() {
        return filterEndDate;
    }
    
    public void setFilterEndDate(Date filterEndDate) {
        this.filterEndDate = filterEndDate;
    }
    
    public String getFilterRoomNumber() {
        return filterRoomNumber;
    }
    
    public void setFilterRoomNumber(String filterRoomNumber) {
        this.filterRoomNumber = filterRoomNumber;
    }
    
    public Booking.BookingStatus getFilterStatus() {
        return filterStatus;
    }
    
    public void setFilterStatus(Booking.BookingStatus filterStatus) {
        this.filterStatus = filterStatus;
    }
    
    public String getFilterGuestName() {
        return filterGuestName;
    }
    
    public void setFilterGuestName(String filterGuestName) {
        this.filterGuestName = filterGuestName;
    }
    
    public String getFilterBookingReference() {
        return filterBookingReference;
    }
    
    public void setFilterBookingReference(String filterBookingReference) {
        this.filterBookingReference = filterBookingReference;
    }
    
    public Map<String, Object> getBookingStatistics() {
        return bookingStatistics;
    }
    
    public void setBookingStatistics(Map<String, Object> bookingStatistics) {
        this.bookingStatistics = bookingStatistics != null ? bookingStatistics : new HashMap<>();
    }
    
    public boolean isStatisticsLoaded() {
        return statisticsLoaded;
    }
    
    public void setStatisticsLoaded(boolean statisticsLoaded) {
        this.statisticsLoaded = statisticsLoaded;
    }
    
    public Booking getSelectedBooking() {
        return selectedBooking;
    }
    
    public void setSelectedBooking(Booking selectedBooking) {
        this.selectedBooking = selectedBooking;
    }
    
    public boolean isShowModificationDialog() {
        return showModificationDialog;
    }
    
    public void setShowModificationDialog(boolean showModificationDialog) {
        this.showModificationDialog = showModificationDialog;
    }
    
    // Business Logic Methods
    
    /**
     * Load all bookings for administrative management.
     * Implements requirement 5.3: Show guest information, room details, dates, and payment status
     */
    public void loadBookings() {
        LOGGER.info("Loading all bookings for admin management");
        
        try {
            allBookings = bookingService.getAllBookings();
            filteredBookings = new ArrayList<>(allBookings);
            
            addInfoMessage("Bookings Loaded", 
                          String.format("Loaded %d total bookings", allBookings.size()));
            
            LOGGER.info(String.format("Successfully loaded %d bookings", allBookings.size()));
            
        } catch (Exception e) {
            String errorMsg = "Error loading bookings: " + e.getMessage();
            addErrorMessage("Loading Error", errorMsg);
            LOGGER.log(Level.SEVERE, "Error loading bookings", e);
        }
    }
    
    /**
     * Filter bookings based on selected criteria.
     * Implements requirements 5.2, 5.3: Allow filtering by date range and room number
     */
    public void filterBookings() {
        LOGGER.info("Filtering bookings with criteria: startDate=" + filterStartDate + 
                   ", endDate=" + filterEndDate + ", roomNumber=" + filterRoomNumber + 
                   ", status=" + filterStatus + ", guestName=" + filterGuestName + 
                   ", reference=" + filterBookingReference);
        
        try {
            // Validate session security first
            if (!SessionSecurityManager.isCurrentSessionValid()) {
                addErrorMessage("Session Error", "Your session has expired. Please log in again.");
                return;
            }
            
            // Validate and sanitize filter inputs
            if (!validateAndSanitizeFilterInputs()) {
                return; // Error messages already added
            }
            
            // Start with all bookings
            filteredBookings = new ArrayList<>(allBookings);
            
            // Apply date range filter (Requirement 5.2)
            if (filterStartDate != null || filterEndDate != null) {
                filteredBookings = filteredBookings.stream()
                    .filter(booking -> {
                        Date bookingDate = booking.getCheckInDate();
                        if (bookingDate == null) return false;
                        
                        boolean afterStart = filterStartDate == null || 
                                           !bookingDate.before(filterStartDate);
                        boolean beforeEnd = filterEndDate == null || 
                                          !bookingDate.after(filterEndDate);
                        
                        return afterStart && beforeEnd;
                    })
                    .collect(ArrayList::new, (list, item) -> list.add(item), (list1, list2) -> list1.addAll(list2));
            }
            
            // Apply room number filter (Requirement 5.2)
            if (filterRoomNumber != null && !filterRoomNumber.trim().isEmpty()) {
                final String roomFilter = filterRoomNumber.trim().toLowerCase();
                filteredBookings = filteredBookings.stream()
                    .filter(booking -> booking.getRoom() != null && 
                           booking.getRoom().getRoomNumber() != null &&
                           booking.getRoom().getRoomNumber().toLowerCase().contains(roomFilter))
                    .collect(ArrayList::new, (list, item) -> list.add(item), (list1, list2) -> list1.addAll(list2));
            }
            
            // Apply status filter
            if (filterStatus != null) {
                filteredBookings = filteredBookings.stream()
                    .filter(booking -> booking.getStatus() == filterStatus)
                    .collect(ArrayList::new, (list, item) -> list.add(item), (list1, list2) -> list1.addAll(list2));
            }
            
            // Apply guest name filter
            if (filterGuestName != null && !filterGuestName.trim().isEmpty()) {
                final String guestFilter = filterGuestName.trim().toLowerCase();
                filteredBookings = filteredBookings.stream()
                    .filter(booking -> booking.getGuest() != null &&
                           booking.getGuest().getFullName().toLowerCase().contains(guestFilter))
                    .collect(ArrayList::new, (list, item) -> list.add(item), (list1, list2) -> list1.addAll(list2));
            }
            
            // Apply booking reference filter
            if (filterBookingReference != null && !filterBookingReference.trim().isEmpty()) {
                final String refFilter = filterBookingReference.trim().toLowerCase();
                filteredBookings = filteredBookings.stream()
                    .filter(booking -> booking.getBookingReference() != null &&
                           booking.getBookingReference().toLowerCase().contains(refFilter))
                    .collect(ArrayList::new, (list, item) -> list.add(item), (list1, list2) -> list1.addAll(list2));
            }
            
            addInfoMessage("Filter Applied", 
                          String.format("Found %d booking%s matching the filter criteria", 
                                      filteredBookings.size(), 
                                      filteredBookings.size() == 1 ? "" : "s"));
            
            // Extend session timeout for active admin
            SessionSecurityManager.extendSessionTimeout();
            
            LOGGER.info(String.format("Filter applied: %d bookings match criteria", filteredBookings.size()));
            
        } catch (Exception e) {
            String errorMsg = "Error filtering bookings: " + e.getMessage();
            addErrorMessage("Filter Error", errorMsg);
            LOGGER.log(Level.SEVERE, "Error filtering bookings", e);
        }
    }
    
    /**
     * Validate and sanitize filter inputs for security
     * 
     * @return true if inputs are valid and sanitized, false otherwise
     */
    private boolean validateAndSanitizeFilterInputs() {
        boolean isValid = true;
        
        // Validate and sanitize room number filter
        if (filterRoomNumber != null && !filterRoomNumber.trim().isEmpty()) {
            if (SecurityUtil.containsXssPatterns(filterRoomNumber) || 
                !SecurityUtil.isSqlInjectionSafe(filterRoomNumber)) {
                addErrorMessage("Security Error", "Invalid room number filter detected.");
                SecurityUtil.logSecurityEvent("XSS/SQL Injection Attempt", 
                    "Room number filter: " + filterRoomNumber);
                isValid = false;
            } else {
                filterRoomNumber = SecurityUtil.sanitizeForDisplay(filterRoomNumber);
            }
        }
        
        // Validate and sanitize guest name filter
        if (filterGuestName != null && !filterGuestName.trim().isEmpty()) {
            if (SecurityUtil.containsXssPatterns(filterGuestName) || 
                !SecurityUtil.isSqlInjectionSafe(filterGuestName)) {
                addErrorMessage("Security Error", "Invalid guest name filter detected.");
                SecurityUtil.logSecurityEvent("XSS/SQL Injection Attempt", 
                    "Guest name filter: " + filterGuestName);
                isValid = false;
            } else {
                filterGuestName = SecurityUtil.sanitizeForDisplay(filterGuestName);
            }
        }
        
        // Validate and sanitize booking reference filter
        if (filterBookingReference != null && !filterBookingReference.trim().isEmpty()) {
            if (SecurityUtil.containsXssPatterns(filterBookingReference) || 
                !SecurityUtil.isSqlInjectionSafe(filterBookingReference)) {
                addErrorMessage("Security Error", "Invalid booking reference filter detected.");
                SecurityUtil.logSecurityEvent("XSS/SQL Injection Attempt", 
                    "Booking reference filter: " + filterBookingReference);
                isValid = false;
            } else {
                filterBookingReference = SecurityUtil.sanitizeForDisplay(filterBookingReference);
            }
        }
        
        return isValid;
    }
    
    /**
     * Clear all filters and show all bookings
     */
    public void clearFilters() {
        filterStartDate = null;
        filterEndDate = null;
        filterRoomNumber = null;
        filterStatus = null;
        filterGuestName = null;
        filterBookingReference = null;
        
        filteredBookings = new ArrayList<>(allBookings);
        
        addInfoMessage("Filters Cleared", "All filters have been cleared. Showing all bookings.");
        LOGGER.info("All filters cleared");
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