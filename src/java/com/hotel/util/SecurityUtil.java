package com.hotel.util;

import java.util.regex.Pattern;
import java.util.logging.Logger;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

/**
 * Security utility class for input validation, sanitization, and XSS prevention.
 * Provides comprehensive security measures for the Hotel Room Booking System.
 * 
 * Requirements: 6.4 - Input validation and SQL injection prevention
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class SecurityUtil {
    
    private static final Logger LOGGER = Logger.getLogger(SecurityUtil.class.getName());
    
    // Regular expressions for input validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[\\+]?[1-9]?[0-9]{7,15}$"
    );
    
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[a-zA-Z\\s\\-\\.]{1,100}$"
    );
    
    private static final Pattern ROOM_NUMBER_PATTERN = Pattern.compile(
        "^[A-Z0-9]{1,10}$"
    );
    
    private static final Pattern BOOKING_REFERENCE_PATTERN = Pattern.compile(
        "^[A-Z0-9]{6,20}$"
    );
    
    // XSS prevention patterns
    private static final Pattern SCRIPT_PATTERN = Pattern.compile(
        "<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile(
        "<[^>]+>", Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern JAVASCRIPT_PATTERN = Pattern.compile(
        "javascript:", Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern VBSCRIPT_PATTERN = Pattern.compile(
        "vbscript:", Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern ONLOAD_PATTERN = Pattern.compile(
        "onload[^=]*=", Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern ONERROR_PATTERN = Pattern.compile(
        "onerror[^=]*=", Pattern.CASE_INSENSITIVE
    );
    
    // SQL injection prevention patterns
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        ".*(union|select|insert|delete|update|drop|create|alter|exec|execute|script|declare).*",
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern SQL_COMMENT_PATTERN = Pattern.compile(
        ".*(--|#|/\\*|\\*/).*"
    );
    
    /**
     * Private constructor to prevent instantiation
     */
    private SecurityUtil() {
        // Utility class
    }
    
    /**
     * Sanitize input string to prevent XSS attacks
     * 
     * @param input the input string to sanitize
     * @return sanitized string safe for display
     */
    public static String sanitizeForDisplay(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        
        String sanitized = input.trim();
        
        // Remove script tags
        sanitized = SCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        
        // Remove HTML tags
        sanitized = HTML_TAG_PATTERN.matcher(sanitized).replaceAll("");
        
        // Remove javascript: and vbscript: protocols
        sanitized = JAVASCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = VBSCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        
        // Remove event handlers
        sanitized = ONLOAD_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = ONERROR_PATTERN.matcher(sanitized).replaceAll("");
        
        // Encode HTML entities
        sanitized = encodeHtmlEntities(sanitized);
        
        LOGGER.fine("Input sanitized for display: " + (input.equals(sanitized) ? "no changes" : "modified"));
        
        return sanitized;
    }
    
    /**
     * Encode HTML entities to prevent XSS
     * 
     * @param input the input string to encode
     * @return HTML-encoded string
     */
    public static String encodeHtmlEntities(String input) {
        if (input == null) {
            return null;
        }
        
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("/", "&#x2F;");
    }
    
    /**
     * Validate input against SQL injection patterns
     * 
     * @param input the input string to validate
     * @return true if input is safe, false if potentially malicious
     */
    public static boolean isSqlInjectionSafe(String input) {
        if (input == null || input.trim().isEmpty()) {
            return true;
        }
        
        String cleanInput = input.trim().toLowerCase();
        
        // Check for SQL injection patterns
        if (SQL_INJECTION_PATTERN.matcher(cleanInput).matches()) {
            LOGGER.warning("Potential SQL injection detected: " + input);
            return false;
        }
        
        // Check for SQL comments
        if (SQL_COMMENT_PATTERN.matcher(cleanInput).matches()) {
            LOGGER.warning("SQL comment pattern detected: " + input);
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate email address format
     * 
     * @param email the email address to validate
     * @return true if valid email format, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String cleanEmail = email.trim().toLowerCase();
        
        // Check basic format
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            return false;
        }
        
        // Additional security checks
        if (!isSqlInjectionSafe(cleanEmail)) {
            return false;
        }
        
        // Check for XSS patterns
        if (containsXssPatterns(cleanEmail)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate phone number format
     * 
     * @param phone the phone number to validate
     * @return true if valid phone format, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        // Remove common phone number formatting characters
        String cleanPhone = phone.replaceAll("[\\s\\-\\(\\)\\.]", "");
        
        // Check basic format
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            return false;
        }
        
        // Security checks
        if (!isSqlInjectionSafe(phone)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate name (first name, last name) format
     * 
     * @param name the name to validate
     * @return true if valid name format, false otherwise
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        
        String cleanName = name.trim();
        
        // Check basic format (letters, spaces, hyphens, dots only)
        if (!NAME_PATTERN.matcher(cleanName).matches()) {
            return false;
        }
        
        // Security checks
        if (!isSqlInjectionSafe(cleanName)) {
            return false;
        }
        
        if (containsXssPatterns(cleanName)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate room number format
     * 
     * @param roomNumber the room number to validate
     * @return true if valid room number format, false otherwise
     */
    public static boolean isValidRoomNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            return false;
        }
        
        String cleanRoomNumber = roomNumber.trim().toUpperCase();
        
        // Check basic format (alphanumeric only)
        if (!ROOM_NUMBER_PATTERN.matcher(cleanRoomNumber).matches()) {
            return false;
        }
        
        // Security checks
        if (!isSqlInjectionSafe(roomNumber)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate booking reference format
     * 
     * @param bookingReference the booking reference to validate
     * @return true if valid booking reference format, false otherwise
     */
    public static boolean isValidBookingReference(String bookingReference) {
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            return false;
        }
        
        String cleanReference = bookingReference.trim().toUpperCase();
        
        // Check basic format (alphanumeric only, 6-20 characters)
        if (!BOOKING_REFERENCE_PATTERN.matcher(cleanReference).matches()) {
            return false;
        }
        
        // Security checks
        if (!isSqlInjectionSafe(bookingReference)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate text input for general use (descriptions, addresses, etc.)
     * 
     * @param text the text to validate
     * @param maxLength maximum allowed length
     * @return true if valid text, false otherwise
     */
    public static boolean isValidText(String text, int maxLength) {
        if (text == null) {
            return true; // null is acceptable for optional fields
        }
        
        if (text.length() > maxLength) {
            return false;
        }
        
        // Security checks
        if (!isSqlInjectionSafe(text)) {
            return false;
        }
        
        if (containsXssPatterns(text)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Check if input contains XSS patterns
     * 
     * @param input the input to check
     * @return true if XSS patterns detected, false otherwise
     */
    public static boolean containsXssPatterns(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        
        String lowerInput = input.toLowerCase();
        
        // Check for script tags
        if (lowerInput.contains("<script") || lowerInput.contains("</script>")) {
            return true;
        }
        
        // Check for javascript: protocol
        if (lowerInput.contains("javascript:")) {
            return true;
        }
        
        // Check for vbscript: protocol
        if (lowerInput.contains("vbscript:")) {
            return true;
        }
        
        // Check for event handlers
        if (lowerInput.contains("onload=") || lowerInput.contains("onerror=") ||
            lowerInput.contains("onclick=") || lowerInput.contains("onmouseover=")) {
            return true;
        }
        
        // Check for iframe tags
        if (lowerInput.contains("<iframe") || lowerInput.contains("</iframe>")) {
            return true;
        }
        
        // Check for object/embed tags
        if (lowerInput.contains("<object") || lowerInput.contains("<embed")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Sanitize input for database storage (removes XSS but preserves some formatting)
     * 
     * @param input the input string to sanitize
     * @return sanitized string safe for database storage
     */
    public static String sanitizeForStorage(String input) {
        if (input == null) {
            return null;
        }
        
        String sanitized = input.trim();
        
        // Remove dangerous script content but preserve basic formatting
        sanitized = SCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = JAVASCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = VBSCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = ONLOAD_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = ONERROR_PATTERN.matcher(sanitized).replaceAll("");
        
        return sanitized;
    }
    
    /**
     * Validate session security and check for session hijacking
     * 
     * @return true if session is valid and secure, false otherwise
     */
    public static boolean isSessionSecure() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return false;
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return false;
            }
            
            // Check session timeout
            long currentTime = System.currentTimeMillis();
            long lastAccessTime = session.getLastAccessedTime();
            int maxInactiveInterval = session.getMaxInactiveInterval() * 1000; // Convert to milliseconds
            
            if (currentTime - lastAccessTime > maxInactiveInterval) {
                LOGGER.warning("Session timeout detected");
                return false;
            }
            
            // Additional session validation can be added here
            // (e.g., IP address validation, user agent validation)
            
            return true;
            
        } catch (Exception e) {
            LOGGER.warning("Error validating session security: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Generate secure session token for CSRF protection
     * 
     * @return secure random token
     */
    public static String generateSecureToken() {
        // Simple implementation - in production, use SecureRandom
        return String.valueOf(System.currentTimeMillis() + Math.random()).replace(".", "");
    }
    
    /**
     * Validate CSRF token
     * 
     * @param sessionToken token stored in session
     * @param requestToken token from request
     * @return true if tokens match, false otherwise
     */
    public static boolean isValidCsrfToken(String sessionToken, String requestToken) {
        if (sessionToken == null || requestToken == null) {
            return false;
        }
        
        return sessionToken.equals(requestToken);
    }
    
    /**
     * Log security event for monitoring
     * 
     * @param event the security event description
     * @param details additional details about the event
     */
    public static void logSecurityEvent(String event, String details) {
        LOGGER.warning("SECURITY EVENT: " + event + " - " + details);
        
        // In a production system, this would integrate with a security monitoring system
        // For now, we just log to the application logger
    }
    
    /**
     * Comprehensive input validation for guest information
     * 
     * @param firstName guest first name
     * @param lastName guest last name
     * @param email guest email
     * @param phone guest phone
     * @param address guest address (optional)
     * @return validation result with error messages
     */
    public static ValidationResult validateGuestInput(String firstName, String lastName, 
                                                     String email, String phone, String address) {
        ValidationResult result = new ValidationResult();
        
        // Validate first name
        if (!isValidName(firstName)) {
            result.addError("firstName", "Invalid first name format");
        }
        
        // Validate last name
        if (!isValidName(lastName)) {
            result.addError("lastName", "Invalid last name format");
        }
        
        // Validate email
        if (!isValidEmail(email)) {
            result.addError("email", "Invalid email address format");
        }
        
        // Validate phone
        if (!isValidPhone(phone)) {
            result.addError("phone", "Invalid phone number format");
        }
        
        // Validate address (optional)
        if (address != null && !address.trim().isEmpty() && !isValidText(address, 500)) {
            result.addError("address", "Invalid address format or too long");
        }
        
        return result;
    }
    
    /**
     * Inner class for validation results
     */
    public static class ValidationResult {
        private boolean valid = true;
        private StringBuilder errors = new StringBuilder();
        
        /**
         *
         * @param field
         * @param message
         */
        public void addError(String field, String message) {
            valid = false;
            if (errors.length() > 0) {
                errors.append("; ");
            }
            errors.append(field).append(": ").append(message);
        }
        
        /**
         *
         * @return
         */
        public boolean isValid() {
            return valid;
        }
        
        /**
         *
         * @return
         */
        public String getErrors() {
            return errors.toString();
        }
    }
}