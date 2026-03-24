/**
 * Hotel Booking System JavaScript
 * Provides client-side functionality for the hotel booking application
 */

// Initialize when document is ready
document.addEventListener('DOMContentLoaded', function() {
    console.log('Hotel Booking System JavaScript loaded');
    
    // Initialize form validation helpers
    initializeFormValidation();
    
    // Initialize date picker helpers
    initializeDatePickers();
    
    // Initialize UI enhancements
    initializeUIEnhancements();
});

/**
 * Initialize form validation helpers
 */
function initializeFormValidation() {
    // Add custom validation styling
    const forms = document.querySelectorAll('form');
    forms.forEach(function(form) {
        form.addEventListener('submit', function(event) {
            // Add any custom validation logic here
            console.log('Form submission detected');
        });
    });
}

/**
 * Initialize date picker helpers
 */
function initializeDatePickers() {
    // Add date picker enhancements
    const dateInputs = document.querySelectorAll('input[type="text"]');
    dateInputs.forEach(function(input) {
        if (input.placeholder && input.placeholder.includes('date')) {
            input.addEventListener('focus', function() {
                console.log('Date input focused');
            });
        }
    });
}

/**
 * Initialize UI enhancements
 */
function initializeUIEnhancements() {
    // Add loading states to buttons
    const buttons = document.querySelectorAll('.ui-button');
    buttons.forEach(function(button) {
        button.addEventListener('click', function() {
            // Add loading state if needed
            console.log('Button clicked: ' + button.textContent);
        });
    });
    
    // Add hover effects
    const cards = document.querySelectorAll('.card');
    cards.forEach(function(card) {
        card.addEventListener('mouseenter', function() {
            card.style.transform = 'translateY(-2px)';
            card.style.boxShadow = '0 4px 8px rgba(0,0,0,0.1)';
        });
        
        card.addEventListener('mouseleave', function() {
            card.style.transform = 'translateY(0)';
            card.style.boxShadow = '0 2px 4px rgba(0,0,0,0.05)';
        });
    });
}

/**
 * Show loading dialog
 */
function showLoading(message) {
    message = message || 'Loading...';
    console.log('Loading: ' + message);
    // Implementation would show a loading overlay
}

/**
 * Hide loading dialog
 */
function hideLoading() {
    console.log('Loading hidden');
    // Implementation would hide the loading overlay
}

/**
 * Show success message
 */
function showSuccess(message) {
    console.log('Success: ' + message);
    // Implementation would show success notification
}

/**
 * Show error message
 */
function showError(message) {
    console.log('Error: ' + message);
    // Implementation would show error notification
}

/**
 * Validate date range
 */
function validateDateRange(startDate, endDate) {
    if (!startDate || !endDate) {
        return false;
    }
    
    const start = new Date(startDate);
    const end = new Date(endDate);
    const today = new Date();
    
    // Check if start date is today or later
    if (start < today.setHours(0, 0, 0, 0)) {
        return false;
    }
    
    // Check if end date is after start date
    if (end <= start) {
        return false;
    }
    
    return true;
}

/**
 * Format currency
 */
function formatCurrency(amount) {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
}

/**
 * Calculate nights between dates
 */
function calculateNights(checkIn, checkOut) {
    if (!checkIn || !checkOut) {
        return 0;
    }
    
    const start = new Date(checkIn);
    const end = new Date(checkOut);
    const diffTime = Math.abs(end - start);
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    
    return diffDays;
}

// Export functions for global use
window.HotelBooking = {
    showLoading: showLoading,
    hideLoading: hideLoading,
    showSuccess: showSuccess,
    showError: showError,
    validateDateRange: validateDateRange,
    formatCurrency: formatCurrency,
    calculateNights: calculateNights
};