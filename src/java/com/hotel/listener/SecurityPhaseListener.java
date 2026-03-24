package com.hotel.listener;

import com.hotel.util.SessionSecurityManager;
import java.util.logging.Logger;
import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;
import javax.servlet.http.HttpSession;

/**
 * Security Phase Listener for JSF request lifecycle.
 * Validates session security on each request and handles timeout.
 * 
 * Requirements: 6.1, 6.3 - Secure session management and timeout handling
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class SecurityPhaseListener implements PhaseListener {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(SecurityPhaseListener.class.getName());
    
    /**
     * Get the phase ID this listener is interested in
     * 
     * @return PhaseId.RESTORE_VIEW to validate on every request
     */
    @Override
    public PhaseId getPhaseId() {
        return PhaseId.RESTORE_VIEW;
    }
    
    /**
     * Handle before phase - validate session security
     * 
     * @param event the phase event
     */
    @Override
    public void beforePhase(PhaseEvent event) {
        try {
            FacesContext facesContext = event.getFacesContext();
            if (facesContext == null) {
                return;
            }
            
            // Skip validation for certain pages (login, public pages)
            String viewId = facesContext.getViewRoot() != null ? 
                           facesContext.getViewRoot().getViewId() : "";
            
            if (isPublicPage(viewId)) {
                return;
            }
            
            // Get current session
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            
            // If no session exists for protected pages, redirect to home
            if (session == null) {
                LOGGER.info("No session found for protected page: " + viewId);
                redirectToHome(facesContext);
                return;
            }
            
            // Validate session security
            if (!SessionSecurityManager.validateSessionSecurity(session)) {
                LOGGER.warning("Session security validation failed for: " + session.getId());
                
                // Invalidate insecure session
                SessionSecurityManager.cleanupSession(session);
                session.invalidate();
                
                // Redirect to home with timeout message
                redirectToTimeoutPage(facesContext);
                return;
            }
            
            // Check if session is approaching timeout (warn at 5 minutes remaining)
            if (SessionSecurityManager.isSessionApproachingTimeout(5)) {
                int remainingMinutes = SessionSecurityManager.getRemainingSessionTimeMinutes();
                LOGGER.info("Session approaching timeout: " + remainingMinutes + " minutes remaining");
                
                // Add warning message to context (will be displayed if page has messages component)
                facesContext.addMessage(null, 
                    new javax.faces.application.FacesMessage(
                        javax.faces.application.FacesMessage.SEVERITY_WARN,
                        "Session Warning",
                        "Your session will expire in " + remainingMinutes + " minutes. " +
                        "Please save your work or extend your session."
                    )
                );
            }
            
        } catch (Exception e) {
            LOGGER.warning("Error in security phase listener: " + e.getMessage());
        }
    }
    
    /**
     * Handle after phase - no action needed
     * 
     * @param event the phase event
     */
    @Override
    public void afterPhase(PhaseEvent event) {
        // No action needed after phase
    }
    
    /**
     * Check if the current page is a public page that doesn't require session validation
     * 
     * @param viewId the view ID to check
     * @return true if public page, false if protected
     */
    private boolean isPublicPage(String viewId) {
        if (viewId == null || viewId.isEmpty()) {
            return true;
        }
        
        // Define public pages that don't require session validation
        return viewId.equals("/index.xhtml") || 
               viewId.equals("/search-results.xhtml") ||
               viewId.startsWith("/resources/") ||
               viewId.startsWith("/javax.faces.resource/");
    }
    
    /**
     * Redirect to home page
     * 
     * @param facesContext the faces context
     */
    private void redirectToHome(FacesContext facesContext) {
        try {
            String contextPath = facesContext.getExternalContext().getRequestContextPath();
            facesContext.getExternalContext().redirect(contextPath + "/index.xhtml");
            facesContext.responseComplete();
        } catch (Exception e) {
            LOGGER.warning("Error redirecting to home: " + e.getMessage());
        }
    }
    
    /**
     * Redirect to timeout page with message
     * 
     * @param facesContext the faces context
     */
    private void redirectToTimeoutPage(FacesContext facesContext) {
        try {
            String contextPath = facesContext.getExternalContext().getRequestContextPath();
            facesContext.getExternalContext().redirect(
                contextPath + "/index.xhtml?timeout=true");
            facesContext.responseComplete();
        } catch (Exception e) {
            LOGGER.warning("Error redirecting to timeout page: " + e.getMessage());
        }
    }
}