/**
 * Admin Dashboard JavaScript Enhancements
 * Improves user experience with smooth interactions and loading feedback
 */

// Initialize when document is ready
document.addEventListener('DOMContentLoaded', function() {
    initializeAdminDashboard();
});

function initializeAdminDashboard() {
    // Add loading states to buttons
    addButtonLoadingStates();
    
    // Optimize table performance
    optimizeTablePerformance();
    
    // Add keyboard shortcuts
    addKeyboardShortcuts();
    
    // Initialize tooltips
    initializeTooltips();
}

/**
 * Add loading states to buttons for better UX
 */
function addButtonLoadingStates() {
    // Find all command buttons
    const buttons = document.querySelectorAll('.ui-button');
    
    buttons.forEach(button => {
        button.addEventListener('click', function() {
            // Add loading class if not already present
            if (!this.classList.contains('ui-state-loading')) {
                this.classList.add('ui-state-loading');
                
                // Remove loading state after 3 seconds as fallback
                setTimeout(() => {
                    this.classList.remove('ui-state-loading');
                }, 3000);
            }
        });
    });
}

/**
 * Optimize table performance with virtual scrolling hints
 */
function optimizeTablePerformance() {
    const tables = document.querySelectorAll('.ui-datatable');
    
    tables.forEach(table => {
        // Add performance hints
        table.style.willChange = 'transform';
        
        // Optimize row rendering
        const rows = table.querySelectorAll('tbody tr');
        rows.forEach((row, index) => {
            // Lazy load non-visible rows
            if (index > 10) {
                row.style.transform = 'translateZ(0)'; // Force GPU acceleration
            }
        });
    });
}

/**
 * Add keyboard shortcuts for common actions
 */
function addKeyboardShortcuts() {
    document.addEventListener('keydown', function(e) {
        // Ctrl+R or F5 - Refresh data
        if ((e.ctrlKey && e.key === 'r') || e.key === 'F5') {
            e.preventDefault();
            const refreshButton = document.querySelector('[title*="Refresh"]');
            if (refreshButton) {
                refreshButton.click();
            }
        }
        
        // Ctrl+N - Add new room
        if (e.ctrlKey && e.key === 'n') {
            e.preventDefault();
            const addButton = document.querySelector('[value="Add New Room"]');
            if (addButton) {
                addButton.click();
            }
        }
        
        // Escape - Close dialogs
        if (e.key === 'Escape') {
            // Close any open PrimeFaces dialogs
            if (typeof PF !== 'undefined') {
                const dialogs = ['addRoomDialog'];
                dialogs.forEach(dialogVar => {
                    try {
                        const dialog = PF(dialogVar);
                        if (dialog && dialog.isVisible()) {
                            dialog.hide();
                        }
                    } catch (ex) {
                        // Dialog doesn't exist, ignore
                    }
                });
            }
        }
    });
}

/**
 * Initialize enhanced tooltips
 */
function initializeTooltips() {
    // Add tooltips to buttons without titles
    const buttons = document.querySelectorAll('.ui-button:not([title])');
    
    buttons.forEach(button => {
        const text = button.textContent || button.value;
        if (text) {
            button.title = text;
        }
    });
}

/**
 * Show loading overlay with custom message
 */
function showLoadingOverlay(message = 'Loading...') {
    if (typeof PF !== 'undefined' && PF('loadingOverlay')) {
        // Update loading message if possible
        const loadingText = document.querySelector('.ui-blockui p');
        if (loadingText) {
            loadingText.textContent = message;
        }
        PF('loadingOverlay').show();
    }
}

/**
 * Hide loading overlay
 */
function hideLoadingOverlay() {
    if (typeof PF !== 'undefined' && PF('loadingOverlay')) {
        PF('loadingOverlay').hide();
    }
}

/**
 * Enhanced AJAX error handling
 */
function handleAjaxError(xhr, status, error) {
    console.error('AJAX Error:', status, error);
    hideLoadingOverlay();
    
    // Show user-friendly error message
    if (typeof PF !== 'undefined') {
        // Try to show error in messages
        const messagesContainer = document.querySelector('.ui-messages');
        if (messagesContainer) {
            const errorDiv = document.createElement('div');
            errorDiv.className = 'ui-messages-error ui-corner-all';
            errorDiv.innerHTML = `
                <div class="ui-messages-error-detail">
                    <span class="ui-messages-error-icon"></span>
                    Operation failed. Please try again.
                </div>
            `;
            messagesContainer.appendChild(errorDiv);
            
            // Auto-remove after 5 seconds
            setTimeout(() => {
                errorDiv.remove();
            }, 5000);
        }
    }
}

/**
 * Debounce function for search inputs
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * Initialize search optimization
 */
function initializeSearchOptimization() {
    const searchInputs = document.querySelectorAll('input[placeholder*="search"], input[placeholder*="Search"]');
    
    searchInputs.forEach(input => {
        // Add debounced search
        const debouncedSearch = debounce(() => {
            // Trigger search after user stops typing
            const event = new Event('change', { bubbles: true });
            input.dispatchEvent(event);
        }, 300);
        
        input.addEventListener('input', debouncedSearch);
    });
}

// Initialize search optimization when DOM is ready
document.addEventListener('DOMContentLoaded', initializeSearchOptimization);

// Global error handler for AJAX requests
if (typeof jsf !== 'undefined') {
    jsf.ajax.addOnError(handleAjaxError);
}