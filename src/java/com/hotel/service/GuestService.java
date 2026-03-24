package com.hotel.service;

import com.hotel.dao.GuestDAO;
import com.hotel.entity.Guest;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service layer for Guest management operations.
 * Implements guest information validation and storage.
 * Provides guest lookup and management operations.
 * Includes comprehensive guest data validation methods.
 * 
 * Requirements: 3.2, 4.1
 * - 3.2: Validate all required guest information during booking form submission
 * - 4.1: Store guest details as part of booking creation process
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class GuestService {
    
    private static final Logger LOGGER = Logger.getLogger(GuestService.class.getName());
    
    private final GuestDAO guestDAO;
    
    /**
     * Constructor with dependency injection
     */
    public GuestService() {
        this.guestDAO = new GuestDAO();
    }
    
    /**
     * Constructor for testing with DAO injection
     * @param guestDAO
     */
    public GuestService(GuestDAO guestDAO) {
        this.guestDAO = guestDAO;
    }
    
    /**
     * Save a new guest with comprehensive validation
     * Implements requirement 4.1: Store guest details
     * 
     * @param guest the guest to save
     * @return the saved guest with generated ID
     * @throws IllegalArgumentException if guest data is invalid
     */
    public Guest saveGuest(Guest guest) {
        LOGGER.info("Attempting to save guest: " + (guest != null ? guest.getEmail() : "null"));
        
        // Validate guest information (requirement 3.2)
        if (!validateGuestInformation(guest)) {
            String errorMsg = "Guest validation failed: " + getValidationErrors(guest);
            LOGGER.warning(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        
        try {
            Guest savedGuest = guestDAO.save(guest);
            LOGGER.info("Successfully saved guest: " + savedGuest.getFullName() + " (ID: " + savedGuest.getId() + ")");
            return savedGuest;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save guest: " + guest.getEmail(), e);
            throw new RuntimeException("Unable to save guest information", e);
        }
    }
    
    /**
     * Find guest by email address
     * Primary lookup method for guest identification during booking process
     * 
     * @param email the email address to search for
     * @return Guest object or null if not found
     */
    public Guest findGuestByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            LOGGER.warning("Attempted to find guest with null or empty email");
            return null;
        }
        
        try {
            Guest guest = guestDAO.findByEmail(email.trim().toLowerCase());
            if (guest != null) {
                LOGGER.fine("Found guest by email: " + email);
            } else {
                LOGGER.fine("No guest found with email: " + email);
            }
            return guest;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding guest by email: " + email, e);
            throw new RuntimeException("Unable to find guest by email", e);
        }
    }
    
    /**
     * Find guest by ID
     * 
     * @param id the guest ID
     * @return Guest object or null if not found
     */
    public Guest findGuestById(Long id) {
        if (id == null) {
            LOGGER.warning("Attempted to find guest with null ID");
            return null;
        }
        
        try {
            Guest guest = guestDAO.findById(id);
            if (guest != null) {
                LOGGER.fine("Found guest by ID: " + id);
            } else {
                LOGGER.fine("No guest found with ID: " + id);
            }
            return guest;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding guest by ID: " + id, e);
            throw new RuntimeException("Unable to find guest by ID", e);
        }
    }
    
    /**
     * Find or create a guest by email
     * Useful for booking processes where we want to reuse existing guest data
     * Implements requirement 4.1: Store guest details when needed
     * 
     * @param guest the guest data to find or create
     * @return existing guest if found, or newly created guest
     */
    public Guest findOrCreateGuest(Guest guest) {
        LOGGER.info("Finding or creating guest: " + (guest != null ? guest.getEmail() : "null"));
        
        // Validate guest information first (requirement 3.2)
        if (!validateGuestInformation(guest)) {
            String errorMsg = "Guest validation failed for find or create: " + getValidationErrors(guest);
            LOGGER.warning(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        
        try {
            Guest result = guestDAO.findOrCreate(guest);
            LOGGER.info("Find or create result: " + result.getFullName() + " (ID: " + result.getId() + ")");
            return result;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to find or create guest: " + guest.getEmail(), e);
            throw new RuntimeException("Unable to find or create guest", e);
        }
    }
    
    /**
     * Update existing guest information
     * 
     * @param guest the guest to update
     * @return the updated guest
     */
    public Guest updateGuest(Guest guest) {
        LOGGER.info("Updating guest: " + (guest != null ? guest.getEmail() : "null"));
        
        if (guest == null || guest.getId() == null) {
            throw new IllegalArgumentException("Guest and guest ID are required for update");
        }
        
        // Validate guest information (requirement 3.2)
        if (!validateGuestInformation(guest)) {
            String errorMsg = "Guest validation failed for update: " + getValidationErrors(guest);
            LOGGER.warning(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        
        try {
            Guest updatedGuest = guestDAO.update(guest);
            LOGGER.info("Successfully updated guest: " + updatedGuest.getFullName() + " (ID: " + updatedGuest.getId() + ")");
            return updatedGuest;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to update guest: " + guest.getEmail(), e);
            throw new RuntimeException("Unable to update guest information", e);
        }
    }
    
    /**
     * Search guests by name or email
     * 
     * @param searchTerm the search term to look for
     * @return list of matching guests
     */
    public List<Guest> searchGuests(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            LOGGER.warning("Attempted to search guests with null or empty search term");
            return new ArrayList<>();
        }
        
        try {
            List<Guest> results = guestDAO.searchGuests(searchTerm);
            LOGGER.info("Guest search for '" + searchTerm + "' returned " + results.size() + " results");
            return results;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error searching guests with term: " + searchTerm, e);
            throw new RuntimeException("Unable to search guests", e);
        }
    }
    
    /**
     * Find guests by name
     * 
     * @param firstName the first name to search for
     * @param lastName the last name to search for
     * @return list of guests with matching names
     */
    public List<Guest> findGuestsByName(String firstName, String lastName) {
        if (firstName == null || firstName.trim().isEmpty() || 
            lastName == null || lastName.trim().isEmpty()) {
            LOGGER.warning("Attempted to find guests with incomplete name information");
            return new ArrayList<>();
        }
        
        try {
            List<Guest> results = guestDAO.findByName(firstName, lastName);
            LOGGER.info("Found " + results.size() + " guests with name: " + firstName + " " + lastName);
            return results;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding guests by name: " + firstName + " " + lastName, e);
            throw new RuntimeException("Unable to find guests by name", e);
        }
    }
    
    /**
     * Find guest by phone number
     * 
     * @param phone the phone number to search for
     * @return Guest object or null if not found
     */
    public Guest findGuestByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            LOGGER.warning("Attempted to find guest with null or empty phone");
            return null;
        }
        
        try {
            Guest guest = guestDAO.findByPhone(phone);
            if (guest != null) {
                LOGGER.fine("Found guest by phone: " + phone);
            } else {
                LOGGER.fine("No guest found with phone: " + phone);
            }
            return guest;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error finding guest by phone: " + phone, e);
            throw new RuntimeException("Unable to find guest by phone", e);
        }
    }
    
    /**
     * Get all guests
     * 
     * @return list of all guests
     */
    public List<Guest> getAllGuests() {
        try {
            List<Guest> guests = guestDAO.findAll();
            LOGGER.info("Retrieved " + guests.size() + " total guests");
            return guests;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all guests", e);
            throw new RuntimeException("Unable to retrieve all guests", e);
        }
    }
    
    /**
     * Delete a guest
     * 
     * @param id the ID of the guest to delete
     * @return true if deletion was successful
     */
    public boolean deleteGuest(Long id) {
        if (id == null) {
            LOGGER.warning("Attempted to delete guest with null ID");
            return false;
        }
        
        try {
            boolean deleted = guestDAO.delete(id);
            if (deleted) {
                LOGGER.info("Successfully deleted guest with ID: " + id);
            } else {
                LOGGER.warning("Failed to delete guest with ID: " + id + " (guest may not exist)");
            }
            return deleted;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting guest with ID: " + id, e);
            throw new RuntimeException("Unable to delete guest", e);
        }
    }
    
    /**
     * Count total number of guests
     * 
     * @return total number of guests
     */
    public int getGuestCount() {
        try {
            int count = guestDAO.countGuests();
            LOGGER.fine("Total guest count: " + count);
            return count;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error counting guests", e);
            throw new RuntimeException("Unable to count guests", e);
        }
    }
    
    /**
     * Check if an email address already exists
     * 
     * @param email the email to check
     * @param excludeId guest ID to exclude from the check (for updates)
     * @return true if email exists, false otherwise
     */
    public boolean isEmailExists(String email, Long excludeId) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        try {
            boolean exists = guestDAO.isEmailExists(email, excludeId);
            LOGGER.fine("Email existence check for '" + email + "': " + exists);
            return exists;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error checking email existence: " + email, e);
            throw new RuntimeException("Unable to check email existence", e);
        }
    }
    
    /**
     * Comprehensive guest information validation
     * Implements requirement 3.2: Validate all required guest information
     * 
     * This method performs all necessary validation checks for guest data
     * including required fields, email format, phone format, and business rules.
     * 
     * @param guest the guest to validate
     * @return true if all guest information is valid, false otherwise
     */
    public boolean validateGuestInformation(Guest guest) {
        if (guest == null) {
            LOGGER.warning("Guest validation failed: guest is null");
            return false;
        }
        
        // Check basic validity (required fields)
        if (!guest.isValid()) {
            LOGGER.warning("Guest validation failed: basic validity check failed for " + guest.getEmail());
            return false;
        }
        
        // Use DAO validation which includes email format and phone format checks
        boolean isValid = guestDAO.validateGuestInfo(guest);
        
        if (!isValid) {
            LOGGER.warning("Guest validation failed: DAO validation failed for " + guest.getEmail());
        } else {
            LOGGER.fine("Guest validation passed for: " + guest.getEmail());
        }
        
        return isValid;
    }
    
    /**
     * Validate guest information for booking form submission
     * Specific validation method for requirement 3.2
     * 
     * @param guest the guest information from booking form
     * @return true if guest information is valid for booking, false otherwise
     */
    public boolean validateBookingFormGuest(Guest guest) {
        LOGGER.info("Validating guest information for booking form");
        
        if (!validateGuestInformation(guest)) {
            return false;
        }
        
        // Additional booking-specific validations can be added here
        // For now, the comprehensive validation covers all requirements
        
        LOGGER.info("Booking form guest validation passed for: " + guest.getEmail());
        return true;
    }
    
    /**
     * Get detailed validation error messages for a guest
     * Useful for providing specific feedback to users
     * 
     * @param guest the guest to validate
     * @return string containing all validation errors
     */
    public String getValidationErrors(Guest guest) {
        if (guest == null) {
            return "Guest information is required";
        }
        
        StringBuilder errors = new StringBuilder();
        
        // Check required fields
        if (guest.getFirstName() == null || guest.getFirstName().trim().isEmpty()) {
            errors.append("First name is required. ");
        }
        
        if (guest.getLastName() == null || guest.getLastName().trim().isEmpty()) {
            errors.append("Last name is required. ");
        }
        
        if (guest.getEmail() == null || guest.getEmail().trim().isEmpty()) {
            errors.append("Email address is required. ");
        } else if (!guest.isValidEmail(guest.getEmail())) {
            errors.append("Email address format is invalid. ");
        }
        
        // Check phone format if provided
        if (guest.getPhone() != null && !guest.getPhone().trim().isEmpty() && 
            !guest.isValidPhone(guest.getPhone())) {
            errors.append("Phone number format is invalid. ");
        }
        
        // Check email uniqueness for new guests
        if (guest.getId() == null && guest.getEmail() != null && 
            !guest.getEmail().trim().isEmpty() && 
            isEmailExists(guest.getEmail(), null)) {
            errors.append("Email address is already registered. ");
        }
        
        return errors.toString().trim();
    }
    
    /**
     * Validate guest data for storage operations
     * Implements requirement 4.1: Ensure guest details are valid before storage
     * 
     * @param guest the guest to validate for storage
     * @return true if guest data is valid for storage, false otherwise
     */
    public boolean validateGuestForStorage(Guest guest) {
        LOGGER.info("Validating guest for storage operation");
        
        // Use comprehensive validation
        boolean isValid = validateGuestInformation(guest);
        
        if (isValid) {
            LOGGER.info("Guest validation for storage passed: " + guest.getEmail());
        } else {
            LOGGER.warning("Guest validation for storage failed: " + getValidationErrors(guest));
        }
        
        return isValid;
    }
    
    /**
     * Prepare guest information for booking creation
     * Implements requirement 4.1: Store guest details as part of booking process
     * 
     * This method ensures guest information is properly validated and stored
     * before being used in booking creation.
     * 
     * @param guest the guest information to prepare
     * @return prepared and validated guest ready for booking
     */
    public Guest prepareGuestForBooking(Guest guest) {
        LOGGER.info("Preparing guest for booking: " + (guest != null ? guest.getEmail() : "null"));
        
        // Validate guest information (requirement 3.2)
        if (!validateBookingFormGuest(guest)) {
            String errorMsg = "Guest information validation failed for booking: " + getValidationErrors(guest);
            LOGGER.warning(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        
        // Find or create guest to ensure proper storage (requirement 4.1)
        Guest preparedGuest = findOrCreateGuest(guest);
        
        LOGGER.info("Guest prepared for booking: " + preparedGuest.getFullName() + " (ID: " + preparedGuest.getId() + ")");
        return preparedGuest;
    }
}