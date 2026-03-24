package com.hotel.listener;

import com.hotel.integration.ApplicationIntegrationManager;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Application Startup Listener
 * Ensures all components are properly wired and initialized when the application starts
 * 
 * Requirements: All integration requirements
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
@WebListener
public class ApplicationStartupListener implements ServletContextListener {
    
    private static final Logger LOGGER = Logger.getLogger(ApplicationStartupListener.class.getName());
    
    /**
     *
     * @param sce
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOGGER.info("Hotel Booking System application starting up...");
        
        try {
            // Initialize application integration
            ApplicationIntegrationManager integrationManager = ApplicationIntegrationManager.getInstance();
            
            boolean initialized = integrationManager.initializeApplication();
            
            if (initialized) {
                LOGGER.info("Hotel Booking System application started successfully");
                
                // Store integration manager in servlet context for access
                sce.getServletContext().setAttribute("integrationManager", integrationManager);
                
                // Log integration status
                ApplicationIntegrationManager.IntegrationStatus status = integrationManager.getIntegrationStatus();
                LOGGER.info("Integration Status: " + status.toString());
                
            } else {
                LOGGER.severe("Hotel Booking System application startup failed - integration issues detected");
                
                // Still allow application to start but log the issues
                sce.getServletContext().setAttribute("integrationManager", integrationManager);
                sce.getServletContext().setAttribute("startupError", "Integration initialization failed");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Critical error during application startup", e);
            
            // Store error information for debugging
            sce.getServletContext().setAttribute("startupError", e.getMessage());
            sce.getServletContext().setAttribute("startupException", e);
        }
    }
    
    /**
     *
     * @param sce
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("Hotel Booking System application shutting down...");
        
        try {
            // Cleanup resources if needed
            ApplicationIntegrationManager integrationManager = 
                (ApplicationIntegrationManager) sce.getServletContext().getAttribute("integrationManager");
            
            if (integrationManager != null) {
                // Reset integration status
                integrationManager.resetIntegrationStatus();
            }
            
            LOGGER.info("Hotel Booking System application shutdown completed");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error during application shutdown", e);
        }
    }
}