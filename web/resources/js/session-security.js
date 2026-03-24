/**
 * Session Security JavaScript
 * Provides client-side session management and security features
 */

// Session configuration
const SESSION_CONFIG = {
    timeoutWarning: 25 * 60 * 1000, // 25 minutes (5 minutes before 30-minute timeout)
    checkInterval: 60 * 1000, // Check every minute
    warningShown: false
};

// Initialize session security when document is ready
document.addEventListener('DOMContentLoaded', function() {
    console.log('Session Security JavaScript loaded');
    
    // Only initialize for admin pages
    if (isAdminPage()) {
        initializeSessionSecurity();
    }
});

/**
 * Check if current page is an admin page
 */
function isAdminPage() {
    const path = window.location.pathname;
    return path.includes('admin-') || path.includes('admin/');
}

/**
 * Initialize session security features
 */
function initializeSessionSecurity() {
    // Start session timeout monitoring
    startSessionMonitoring();
    
    // Add activity listeners
    addActivityListeners();
    
    // Add page visibility change listener
    addVisibilityChangeListener();
}

/**
 * Start monitoring session timeout
 */
function startSessionMonitoring() {
    setInterval(function() {
        checkSessionStatus();
    }, SESSION_CONFIG.checkInterval);
}

/**
 * Add activity listeners to reset session timer
 */
function addActivityListeners() {
    const events = ['mousedown', 'mousemove', 'keypress', 'scroll', 'touchstart', 'click'];
    
    events.forEach(function(event) {
        document.addEventListener(event, function() {
            resetSessionTimer();
        }, true);
    });
}

/**
 * Add page visibility change listener
 */
function addVisibilityChangeListener() {
    document.addEventListener('visibilitychange', function() {
        if (document.hidden) {
            console.log('Page hidden - session monitoring paused');
        } else {
            console.log('Page visible - session monitoring resumed');
            checkSessionStatus();
        }
    });
}

/**
 * Reset session timer on user activity
 */
function resetSessionTimer() {
    SESSION_CONFIG.warningShown = false;
    // In a real implementation, this would make an AJAX call to extend the session
    console.log('Session timer reset due to user activity');
}

/**
 * Check current session status
 */
function checkSessionStatus() {
    // In a real implementation, this would check with the server
    // For now, we'll simulate session checking
    console.log('Checking session status...');
    
    // Simulate session timeout warning
    if (!SESSION_CONFIG.warningShown) {
        // This would normally check actual session time from server
        // For demo purposes, we'll show warning after page has been open for a while
        const pageOpenTime = Date.now() - performance.timing.navigationStart;
        
        if (pageOpenTime > SESSION_CONFIG.timeoutWarning) {
            showSessionWarning();
        }
    }
}

/**
 * Show session timeout warning
 */
function showSessionWarning() {
    if (SESSION_CONFIG.warningShown) {
        return;
    }
    
    SESSION_CONFIG.warningShown = true;
    
    const warning = confirm(
        'Your session will expire in 5 minutes due to inactivity.\n\n' +
        'Click OK to extend your session, or Cancel to logout now.'
    );
    
    if (warning) {
        extendSession();
    } else {
        logoutUser();
    }
}

/**
 * Extend user session
 */
function extendSession() {
    console.log('Extending user session...');
    
    // In a real implementation, this would make an AJAX call to extend the session
    // For now, we'll just reset the warning flag
    SESSION_CONFIG.warningShown = false;
    
    // Show confirmation
    if (typeof PF !== 'undefined') {
        // Use PrimeFaces growl if available
        PF('growl').renderMessage({
            summary: 'Session Extended',
            detail: 'Your session has been extended for another 30 minutes.',
            severity: 'info'
        });
    } else {
        alert('Session extended for another 30 minutes.');
    }
}

/**
 * Logout user due to session timeout
 */
function logoutUser() {
    console.log('Logging out user due to session timeout...');
    
    // Redirect to login page
    window.location.href = 'admin-login.xhtml?timeout=true';
}

/**
 * Handle session expired scenario
 */
function handleSessionExpired() {
    alert('Your session has expired. You will be redirected to the login page.');
    logoutUser();
}

/**
 * Secure form submission helper
 */
function secureFormSubmit(formId) {
    const form = document.getElementById(formId);
    if (!form) {
        console.error('Form not found: ' + formId);
        return false;
    }
    
    // Add CSRF token if available
    addCSRFToken(form);
    
    // Validate session before submission
    if (!validateSession()) {
        handleSessionExpired();
        return false;
    }
    
    return true;
}

/**
 * Add CSRF token to form (placeholder)
 */
function addCSRFToken(form) {
    // In a real implementation, this would add a CSRF token
    console.log('CSRF token would be added to form: ' + form.id);
}

/**
 * Validate current session (placeholder)
 */
function validateSession() {
    // In a real implementation, this would validate the session with the server
    console.log('Validating session...');
    return true; // Assume valid for demo
}

/**
 * Clear sensitive data on page unload
 */
window.addEventListener('beforeunload', function() {
    // Clear any sensitive data from memory
    console.log('Clearing sensitive data before page unload...');
    
    // Clear form data if needed
    const forms = document.querySelectorAll('form');
    forms.forEach(function(form) {
        const passwordFields = form.querySelectorAll('input[type="password"]');
        passwordFields.forEach(function(field) {
            field.value = '';
        });
    });
});

// Export functions for global use
window.SessionSecurity = {
    extendSession: extendSession,
    logoutUser: logoutUser,
    handleSessionExpired: handleSessionExpired,
    secureFormSubmit: secureFormSubmit,
    validateSession: validateSession
};