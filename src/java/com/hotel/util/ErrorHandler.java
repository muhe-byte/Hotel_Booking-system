package com.hotel.util;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/**
 * Comprehensive error handling utility for the Hotel Booking System.
 * Provides centralized error handling with retry logic, user-friendly messages,
 * and proper logging for different types of errors.
 * 
 * Requirements: 1.3, 2.3, 6.3
 * - 1.3: Display clear validation messages and prevent search with invalid date combinations
 * - 2.3: Display appropriate message with alternative suggestions when no rooms available
 * - 6.3: Clear temporary booking data and notify user when session expires
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class ErrorHandler {
    
    private static final Logger LOGGER = Logger.getLogger(ErrorHandler.class.getName());
    
    // Error categories

    /**
     *
     */
    public enum ErrorCategory {

        /**
         *
         */
        DATABASE_CONNECTION,

        /**
         *
         */
        VALIDATION,

        /**
         *
         */
        BOOKING_CONFLICT,

        /**
         *
         */
        SESSION_TIMEOUT,

        /**
         *
         */
        SECURITY,

        /**
         *
         */
        BUSINESS_LOGIC,

        /**
         *
         */
        SYSTEM_ERROR
    }
    
    // Retry configuration
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 1000; // 1 second
    private static final long EXPONENTIAL_BACKOFF_MULTIPLIER = 2;
    
    /**
     * Handle database connection errors with retry logic
     * 
     * @param <T>
     * @param operation the database operation to retry
     * @param operationName descriptive name for logging
     * @return result of the operation
     * @throws RuntimeException if all retry attempts fail
     */
    public static <T> T handleDatabaseOperation(DatabaseOperation<T> operation, String operationName) {
        Exception lastException = null;
        long delay = RETRY_DELAY_MS;
        
        for (int attempt = 1; attempt <= MAX_RETRY_ATTEMPTS; attempt++) {
            try {
                LOGGER.fine(String.format("Attempting database operation: %s (attempt %d/%d)", 
                           operationName, attempt, MAX_RETRY_ATTEMPTS));
                
                T result = operation.execute();
                
                if (attempt > 1) {
                    LOGGER.info(String.format("Database operation succeeded on attempt %d: %s", 
                               attempt, operationName));
                }
                
                return result;
                
            } catch (SQLException e) {
                lastException = e;
                
                LOGGER.log(Level.WARNING, 
                          String.format("Database operation failed (attempt %d/%d): %s - %s", 
                                      attempt, MAX_RETRY_ATTEMPTS, operationName, e.getMessage()));
                
                if (attempt < MAX_RETRY_ATTEMPTS) {
                    if (isRetryableError(e)) {
                        try {
                            Thread.sleep(delay);
                            delay *= EXPONENTIAL_BACKOFF_MULTIPLIER;
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Database operation interrupted: " + operationName, ie);
                        }
                    } else {
                        // Non-retryable error, fail immediately
                        break;
                    }
                } else {
                    LOGGER.log(Level.SEVERE, 
                              String.format("Database operation failed after %d attempts: %s", 
                                          MAX_RETRY_ATTEMPTS, operationName), e);
                }
                
            } catch (Exception e) {
                lastException = e;
                LOGGER.log(Level.SEVERE, 
                          String.format("Unexpected error in database operation: %s", operationName), e);
                break; // Don't retry unexpected errors
            }
        }
        
        // All attempts failed
        String userMessage = getUserFriendlyDatabaseErrorMessage(lastException);
        addErrorMessage("Database Error", userMessage);
        throw new RuntimeException("Database operation failed: " + operationName, lastException);
    }
    
    /**
     * Handle booking conflict errors with user notification and resolution suggestions
     * 
     * @param conflictType type of booking conflict
     * @param details additional details about the conflict
     * @param suggestedActions suggested actions for the user
     */
    public static void handleBookingConflict(String conflictType, String details, String suggestedActions) {
        LOGGER.warning(String.format("Booking conflict detected: %s - %s", conflictType, details));
        
        String userMessage = String.format("Booking Conflict: %s. %s", details, suggestedActions);
        addErrorMessage("Booking Unavailable", userMessage);
        
        // Log for analytics and monitoring
        logErrorEvent(ErrorCategory.BOOKING_CONFLICT, conflictType, details);
    }
    
    /**
     * Handle validation errors with helpful messages
     * 
     * @param fieldName name of the field that failed validation
     * @param errorMessage specific error message
     * @param helpText helpful text to guide the user
     */
    public static void handleValidationError(String fieldName, String errorMessage, String helpText) {
        LOGGER.fine(String.format("Validation error for field '%s': %s", fieldName, errorMessage));
        
        String userMessage = String.format("%s %s", errorMessage, helpText != null ? helpText : "");
        addErrorMessage("Validation Error", userMessage.trim());
        
        // Log validation errors for improvement tracking
        logErrorEvent(ErrorCategory.VALIDATION, fieldName, errorMessage);
    }
    
    /**
     * Handle session timeout with proper cleanup and user notification
     * 
     * @param sessionData description of data that will be lost
     * @return navigation outcome for session timeout handling
     */
    public static String handleSessionTimeout(String sessionData) {
        LOGGER.info("Session timeout detected, clearing session data: " + sessionData);
        
        String userMessage = String.format(
            "Your session has expired for security reasons. %s has been cleared. " +
            "Please start your booking process again.",
            sessionData != null ? sessionData : "Your booking information"
        );
        
        addWarningMessage("Session Expired", userMessage);
        
        // Log session timeout for monitoring
        logErrorEvent(ErrorCategory.SESSION_TIMEOUT, "session_expired", sessionData);
        
        return "index?faces-redirect=true"; // Redirect to home page
    }
    
    /**
     * Handle security violations with appropriate logging and user notification
     * 
     * @param violationType type of security violation
     * @param details details about the violation
     * @param userMessage safe message to show to the user
     */
    public static void handleSecurityViolation(String violationType, String details, String userMessage) {
        // Log security violations with high severity
        LOGGER.log(Level.SEVERE, 
                  String.format("Security violation detected: %s - %s", violationType, details));
        
        // Show generic error message to user (don't reveal security details)
        String safeMessage = userMessage != null ? userMessage : 
                           "A security error occurred. Please try again or contact support if the problem persists.";
        
        addErrorMessage("Security Error", safeMessage);
        
        // Log for security monitoring
        logErrorEvent(ErrorCategory.SECURITY, violationType, details);
    }
    
    /**
     * Handle business logic errors with context-appropriate messages
     * 
     * @param operation the business operation that failed
     * @param reason reason for the failure
     * @param suggestedAction suggested action for the user
     */
    public static void handleBusinessLogicError(String operation, String reason, String suggestedAction) {
        LOGGER.warning(String.format("Business logic error in operation '%s': %s", operation, reason));
        
        String userMessage = String.format("%s %s", reason, 
                                         suggestedAction != null ? suggestedAction : "Please try again.");
        
        addErrorMessage("Operation Failed", userMessage);
        
        // Log business logic errors
        logErrorEvent(ErrorCategory.BUSINESS_LOGIC, operation, reason);
    }
    
    /**
     * Handle unexpected system errors with generic user message and detailed logging
     * 
     * @param operation the operation that failed
     * @param exception the exception that occurred
     */
    public static void handleSystemError(String operation, Exception exception) {
        LOGGER.log(Level.SEVERE, 
                  String.format("Unexpected system error in operation: %s", operation), exception);
        
        String userMessage = "An unexpected error occurred. Please try again or contact support if the problem persists.";
        addErrorMessage("System Error", userMessage);
        
        // Log system errors with full stack trace
        logErrorEvent(ErrorCategory.SYSTEM_ERROR, operation, exception.getMessage());
    }
    
    /**
     * Get user-friendly error message for room availability issues
     * 
     * @param requestedDates the dates that were requested
     * @param roomType the room type that was requested
     * @return user-friendly message with suggestions
     */
    public static String getRoomAvailabilityErrorMessage(String requestedDates, String roomType) {
        StringBuilder message = new StringBuilder();
        message.append("No rooms are available for your selected dates");
        
        if (roomType != null && !roomType.trim().isEmpty()) {
            message.append(" in the ").append(roomType).append(" category");
        }
        
        message.append(". ");
        
        // Add helpful suggestions
        message.append("Try adjusting your dates, selecting a different room type, or contact us for assistance.");
        
        return message.toString();
    }
    
    /**
     * Get user-friendly error message for date validation issues
     * 
     * @param checkInDate check-in date
     * @param checkOutDate check-out date
     * @return user-friendly validation message
     */
    public static String getDateValidationErrorMessage(String checkInDate, String checkOutDate) {
        StringBuilder message = new StringBuilder("Please correct your date selection: ");
        
        if (checkInDate == null || checkInDate.trim().isEmpty()) {
            message.append("Check-in date is required. ");
        }
        
        if (checkOutDate == null || checkOutDate.trim().isEmpty()) {
            message.append("Check-out date is required. ");
        } else if (checkInDate != null) {
            message.append("Check-out date must be after check-in date. ");
        }
        
        message.append("Please select valid dates for your stay.");
        
        return message.toString();
    }
    
    /**
     * Determine if a database error is retryable
     * 
     * @param e the SQLException to check
     * @return true if the error is retryable, false otherwise
     */
    private static boolean isRetryableError(SQLException e) {
        if (e == null) {
            return false;
        }
        
        String sqlState = e.getSQLState();
        int errorCode = e.getErrorCode();
        String message = e.getMessage().toLowerCase();
        
        // Connection-related errors (retryable)
        if (sqlState != null && (
            sqlState.startsWith("08") ||  // Connection exception
            sqlState.equals("40001") ||   // Serialization failure
            sqlState.equals("40P01")      // Deadlock detected
        )) {
            return true;
        }
        
        // MySQL-specific retryable errors
        if (errorCode == 1205 ||  // Lock wait timeout
            errorCode == 1213 ||  // Deadlock found
            errorCode == 2006 ||  // MySQL server has gone away
            errorCode == 2013) {  // Lost connection to MySQL server
            return true;
        }
        
        // Message-based detection for connection issues
        if (message.contains("connection") && (
            message.contains("timeout") ||
            message.contains("reset") ||
            message.contains("closed") ||
            message.contains("lost")
        )) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Get user-friendly message for database errors
     * 
     * @param exception the database exception
     * @return user-friendly error message
     */
    private static String getUserFriendlyDatabaseErrorMessage(Exception exception) {
        if (exception instanceof SQLException) {
            SQLException sqlEx = (SQLException) exception;
            String message = sqlEx.getMessage().toLowerCase();
            
            if (message.contains("connection") || message.contains("timeout")) {
                return "We're experiencing connectivity issues. Please try again in a moment.";
            } else if (message.contains("duplicate") || message.contains("unique")) {
                return "This information already exists in our system. Please check your input.";
            } else if (message.contains("foreign key") || message.contains("constraint")) {
                return "There's a data consistency issue. Please contact support for assistance.";
            }
        }
        
        return "We're experiencing technical difficulties. Please try again or contact support if the problem persists.";
    }
    
    /**
     * Log error events for monitoring and analytics
     * 
     * @param category error category
     * @param type specific error type
     * @param details error details
     */
    private static void logErrorEvent(ErrorCategory category, String type, String details) {
        // In a production system, this would integrate with monitoring tools
        LOGGER.info(String.format("ERROR_EVENT: category=%s, type=%s, details=%s", 
                   category, type, details != null ? details : "none"));
    }
    
    /**
     * Add error message to JSF context
     * 
     * @param summary message summary
     * @param detail message detail
     */
    private static void addErrorMessage(String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail);
            context.addMessage(null, message);
        }
    }
    
    /**
     * Add warning message to JSF context
     * 
     * @param summary message summary
     * @param detail message detail
     */
    private static void addWarningMessage(String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_WARN, summary, detail);
            context.addMessage(null, message);
        }
    }
    
    /**
     * Add info message to JSF context
     * 
     * @param summary message summary
     * @param detail message detail
     */
    private static void addInfoMessage(String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, summary, detail);
            context.addMessage(null, message);
        }
    }
    
    /**
     * Functional interface for database operations that can be retried
     * @param <T>
     */
    @FunctionalInterface
    public interface DatabaseOperation<T> {

        /**
         *
         * @return
         * @throws SQLException
         */
        T execute() throws SQLException;
    }
}