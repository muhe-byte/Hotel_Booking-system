package com.hotel.util;

import java.io.Serializable;
import java.util.Date;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

/**
 * Session Security Manager for handling secure session management and timeout.
 * Provides session validation, cleanup, and security monitoring.
 * 
 * Requirements: 6.1, 6.3 - Secure session management and timeout handling
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
public class SessionSecurityManager implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(SessionSecurityManager.class.getName());
    
    // Session timeout in minutes (default: 30 minutes)
    private static final int DEFAULT_SESSION_TIMEOUT = 30;
    
    // Session attributes for security tracking
    private static final String SESSION_CREATED_TIME = "sessionCreatedTime";
    private static final String SESSION_LAST_ACTIVITY = "sessionLastActivity";
    private static final String SESSION_USER_AGENT = "sessionUserAgent";
    private static final String SESSION_IP_ADDRESS = "sessionIpAddress";
    private static final String SESSION_CSRF_TOKEN = "sessionCsrfToken";
    
    /**
     * Initialize secure session with security attributes
     * 
     * @param session the HTTP session to initialize
     */
    public static void initializeSecureSession(HttpSession session) {
        if (session == null) {
            return;
        }
        
        try {
            Date now = new Date();
            
            // Set session timeout (in seconds)
            session.setMaxInactiveInterval(DEFAULT_SESSION_TIMEOUT * 60);
            
            // Store security tracking attributes
            session.setAttribute(SESSION_CREATED_TIME, now);
            session.setAttribute(SESSION_LAST_ACTIVITY, now);
            
            // Store user agent and IP for session validation
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                String userAgent = facesContext.getExternalContext().getRequestHeaderMap().get("User-Agent");
                String ipAddress = getClientIpAddress(facesContext);
                
                session.setAttribute(SESSION_USER_AGENT, userAgent);
                session.setAttribute(SESSION_IP_ADDRESS, ipAddress);
            }
            
            // Generate CSRF token
            String csrfToken = SecurityUtil.generateSecureToken();
            session.setAttribute(SESSION_CSRF_TOKEN, csrfToken);
            
            LOGGER.info("Secure session initialized: " + session.getId());
            
        } catch (Exception e) {
            LOGGER.warning("Error initializing secure session: " + e.getMessage());
        }
    }
    
    /**
     * Validate session security and check for potential hijacking
     * 
     * @param session the HTTP session to validate
     * @return true if session is valid and secure, false otherwise
     */
    public static boolean validateSessionSecurity(HttpSession session) {
        if (session == null) {
            return false;
        }
        
        try {
            // Check if session has required security attributes
            Date createdTime = (Date) session.getAttribute(SESSION_CREATED_TIME);
            Date lastActivity = (Date) session.getAttribute(SESSION_LAST_ACTIVITY);
            String sessionUserAgent = (String) session.getAttribute(SESSION_USER_AGENT);
            String sessionIpAddress = (String) session.getAttribute(SESSION_IP_ADDRESS);
            
            if (createdTime == null || lastActivity == null) {
                LOGGER.warning("Session missing security attributes: " + session.getId());
                return false;
            }
            
            // Check session timeout
            Date now = new Date();
            long inactiveTime = now.getTime() - lastActivity.getTime();
            long maxInactiveTime = session.getMaxInactiveInterval() * 1000L;
            
            if (inactiveTime > maxInactiveTime) {
                LOGGER.warning("Session timeout detected: " + session.getId());
                return false;
            }
            
            // Validate user agent consistency (basic session hijacking protection)
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null && sessionUserAgent != null) {
                String currentUserAgent = facesContext.getExternalContext().getRequestHeaderMap().get("User-Agent");
                if (currentUserAgent != null && !currentUserAgent.equals(sessionUserAgent)) {
                    LOGGER.warning("User agent mismatch detected for session: " + session.getId());
                    SecurityUtil.logSecurityEvent("Session Hijacking Attempt", 
                        "User agent changed for session " + session.getId());
                    return false;
                }
            }
            
            // Validate IP address consistency (optional - can be disabled for mobile users)
            if (facesContext != null && sessionIpAddress != null) {
                String currentIpAddress = getClientIpAddress(facesContext);
                if (currentIpAddress != null && !currentIpAddress.equals(sessionIpAddress)) {
                    // Log but don't invalidate (IP can change legitimately)
                    LOGGER.info("IP address changed for session: " + session.getId() + 
                               " from " + sessionIpAddress + " to " + currentIpAddress);
                }
            }
            
            // Update last activity time
            session.setAttribute(SESSION_LAST_ACTIVITY, now);
            
            return true;
            
        } catch (Exception e) {
            LOGGER.warning("Error validating session security: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Handle session timeout with user notification
     * 
     * @return navigation outcome for timeout handling
     */
    public static String handleSessionTimeout() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                // Add timeout message
                FacesMessage message = new FacesMessage(
                    FacesMessage.SEVERITY_WARN,
                    "Session Timeout",
                    "Your session has expired for security reasons. Please start a new booking process."
                );
                facesContext.addMessage(null, message);
                
                // Invalidate current session
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
                if (session != null) {
                    cleanupSession(session);
                    session.invalidate();
                }
            }
            
            LOGGER.info("Session timeout handled, redirecting to home page");
            return "index?faces-redirect=true";
            
        } catch (Exception e) {
            LOGGER.warning("Error handling session timeout: " + e.getMessage());
            return "index";
        }
    }
    
    /**
     * Clean up session data before invalidation
     * 
     * @param session the session to clean up
     */
    public static void cleanupSession(HttpSession session) {
        if (session == null) {
            return;
        }
        
        try {
            // Log session cleanup
            LOGGER.info("Cleaning up session: " + session.getId());
            
            // Remove sensitive attributes
            session.removeAttribute(SESSION_CSRF_TOKEN);
            session.removeAttribute(SESSION_USER_AGENT);
            session.removeAttribute(SESSION_IP_ADDRESS);
            
            // Clear booking-related session data
            session.removeAttribute("bookingBean");
            session.removeAttribute("adminBean");
            
            LOGGER.fine("Session cleanup completed");
            
        } catch (Exception e) {
            LOGGER.warning("Error during session cleanup: " + e.getMessage());
        }
    }
    
    /**
     * Check if current session is valid and secure
     * 
     * @return true if session is valid, false otherwise
     */
    public static boolean isCurrentSessionValid() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return false;
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return false;
            }
            
            return validateSessionSecurity(session);
            
        } catch (Exception e) {
            LOGGER.warning("Error checking current session validity: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get CSRF token from current session
     * 
     * @return CSRF token or null if not available
     */
    public static String getCurrentCsrfToken() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return null;
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return null;
            }
            
            return (String) session.getAttribute(SESSION_CSRF_TOKEN);
            
        } catch (Exception e) {
            LOGGER.warning("Error getting CSRF token: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Validate CSRF token for current request
     * 
     * @param requestToken the token from the request
     * @return true if token is valid, false otherwise
     */
    public static boolean validateCsrfToken(String requestToken) {
        String sessionToken = getCurrentCsrfToken();
        return SecurityUtil.isValidCsrfToken(sessionToken, requestToken);
    }
    
    /**
     * Extend session timeout for active users
     */
    public static void extendSessionTimeout() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return;
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return;
            }
            
            // Update last activity time
            session.setAttribute(SESSION_LAST_ACTIVITY, new Date());
            
            LOGGER.fine("Session timeout extended for: " + session.getId());
            
        } catch (Exception e) {
            LOGGER.warning("Error extending session timeout: " + e.getMessage());
        }
    }
    
    /**
     * Get session information for monitoring
     * 
     * @return session information string
     */
    public static String getSessionInfo() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return "No active session";
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return "No active session";
            }
            
            Date createdTime = (Date) session.getAttribute(SESSION_CREATED_TIME);
            Date lastActivity = (Date) session.getAttribute(SESSION_LAST_ACTIVITY);
            
            StringBuilder info = new StringBuilder();
            info.append("Session ID: ").append(session.getId()).append("; ");
            info.append("Created: ").append(createdTime != null ? createdTime : "Unknown").append("; ");
            info.append("Last Activity: ").append(lastActivity != null ? lastActivity : "Unknown").append("; ");
            info.append("Max Inactive: ").append(session.getMaxInactiveInterval()).append(" seconds");
            
            return info.toString();
            
        } catch (Exception e) {
            return "Error getting session info: " + e.getMessage();
        }
    }
    
    /**
     * Get client IP address from request
     * 
     * @param facesContext the faces context
     * @return client IP address
     */
    private static String getClientIpAddress(FacesContext facesContext) {
        try {
            // Check for X-Forwarded-For header (proxy/load balancer)
            String xForwardedFor = facesContext.getExternalContext().getRequestHeaderMap().get("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                // Take the first IP in the chain
                return xForwardedFor.split(",")[0].trim();
            }
            
            // Check for X-Real-IP header
            String xRealIp = facesContext.getExternalContext().getRequestHeaderMap().get("X-Real-IP");
            if (xRealIp != null && !xRealIp.isEmpty()) {
                return xRealIp;
            }
            
            // Fall back to remote address
            return facesContext.getExternalContext().getRequestHeaderMap().get("Remote-Addr");
            
        } catch (Exception e) {
            LOGGER.warning("Error getting client IP address: " + e.getMessage());
            return "unknown";
        }
    }
    
    /**
     * Check if session is approaching timeout
     * 
     * @param warningMinutes minutes before timeout to show warning
     * @return true if session is approaching timeout, false otherwise
     */
    public static boolean isSessionApproachingTimeout(int warningMinutes) {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return false;
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return false;
            }
            
            Date lastActivity = (Date) session.getAttribute(SESSION_LAST_ACTIVITY);
            if (lastActivity == null) {
                return false;
            }
            
            Date now = new Date();
            long inactiveTime = now.getTime() - lastActivity.getTime();
            long maxInactiveTime = session.getMaxInactiveInterval() * 1000L;
            long warningTime = warningMinutes * 60 * 1000L;
            
            return (maxInactiveTime - inactiveTime) <= warningTime;
            
        } catch (Exception e) {
            LOGGER.warning("Error checking session timeout warning: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get remaining session time in minutes
     * 
     * @return remaining session time in minutes, or -1 if session invalid
     */
    public static int getRemainingSessionTimeMinutes() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext == null) {
                return -1;
            }
            
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) {
                return -1;
            }
            
            Date lastActivity = (Date) session.getAttribute(SESSION_LAST_ACTIVITY);
            if (lastActivity == null) {
                return -1;
            }
            
            Date now = new Date();
            long inactiveTime = now.getTime() - lastActivity.getTime();
            long maxInactiveTime = session.getMaxInactiveInterval() * 1000L;
            long remainingTime = maxInactiveTime - inactiveTime;
            
            return (int) (remainingTime / (60 * 1000));
            
        } catch (Exception e) {
            LOGGER.warning("Error getting remaining session time: " + e.getMessage());
            return -1;
        }
    }
}