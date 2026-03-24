package com.hotel.listener;

import com.hotel.util.SessionSecurityManager;
import java.util.logging.Logger;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * Session Security Listener for handling session lifecycle events.
 * Implements secure session initialization and cleanup.
 * 
 * Requirements: 6.1, 6.3 - Secure session management and timeout handling
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class SessionSecurityListener implements HttpSessionListener {
    
    private static final Logger LOGGER = Logger.getLogger(SessionSecurityListener.class.getName());
    
    /**
     * Handle session creation with security initialization
     * 
     * @param event the session event
     */
    @Override
    public void sessionCreated(HttpSessionEvent event) {
        HttpSession session = event.getSession();
        
        try {
            LOGGER.info("New session created: " + session.getId());
            
            // Initialize secure session with security attributes
            SessionSecurityManager.initializeSecureSession(session);
            
            LOGGER.fine("Session security initialization completed for: " + session.getId());
            
        } catch (Exception e) {
            LOGGER.warning("Error during session creation: " + e.getMessage());
        }
    }
    
    /**
     * Handle session destruction with proper cleanup
     * 
     * @param event the session event
     */
    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        HttpSession session = event.getSession();
        
        try {
            LOGGER.info("Session destroyed: " + session.getId());
            
            // Clean up session data before destruction
            SessionSecurityManager.cleanupSession(session);
            
            LOGGER.fine("Session cleanup completed for: " + session.getId());
            
        } catch (Exception e) {
            LOGGER.warning("Error during session destruction: " + e.getMessage());
        }
    }
}