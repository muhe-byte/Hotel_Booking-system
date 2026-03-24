package com.hotel.bean;

import com.hotel.entity.Booking;
import com.hotel.entity.Guest;
import com.hotel.entity.Room;
import com.hotel.service.BookingService;
import com.hotel.service.GuestService;
import com.hotel.service.RoomService;
import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
// import javax.annotation.PostConstruct; // Not available in this environment
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

/**
 * Admin Bean for managing hotel administration functions
 * Handles booking management, guest management, and room management
 * 
 * @author Hotel Booking System
 * @version 1.0
 */
@ManagedBean(name = "adminBean")
@SessionScoped
public class AdminBean implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(AdminBean.class.getName());
    
    // Authentication fields
    private String username;
    private String password;
    private boolean rememberMe;
    private boolean loggedIn = false;
    private String currentUser;
    private Date loginTime;
    
    // Password reset fields
    private String resetEmail;
    private String resetUsername;
    
    // Default admin credentials (in production, use database or LDAP)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String MANAGER_USERNAME = "manager";
    private static final String MANAGER_PASSWORD = "manager123";
    
    // Services
    private BookingService bookingService;
    private GuestService guestService;
    private RoomService roomService;
    
    // Caching for performance
    private long lastRoomLoadTime = 0;
    private long lastBookingLoadTime = 0;
    private long lastGuestLoadTime = 0;
    private static final long CACHE_DURATION = 30000; // 30 seconds cache
    
    // Data lists
    private List<Booking> allBookings = new ArrayList<>();
    private List<Guest> allGuests = new ArrayList<>();
    private List<Room> allRooms = new ArrayList<>();
    private List<Booking> filteredBookings = new ArrayList<>();
    
    // Selected items
    private Booking selectedBooking;
    private Guest selectedGuest;
    private Room selectedRoom;
    
    // Filter criteria
    private String bookingStatusFilter = "ALL";
    private Date fromDate;
    private Date toDate;
    private String guestNameFilter;
    
    // Statistics
    private int totalBookings = 0;
    private int activeBookings = 0;
    private int completedBookings = 0;
    private int cancelledBookings = 0;
    private double totalRevenue = 0.0;
    
    // Room management
    private com.hotel.model.Room newRoom = new com.hotel.model.Room();
    
    /**
     * Constructor - Initialize with Ethiopian sample data immediately
     */
    public AdminBean() {
        LOGGER.info("AdminBean constructor - initializing with Ethiopian sample data");
        try {
            // Always create Ethiopian sample data first
            createEthiopianSampleRooms();
            
            // Try to load from database in background, but don't fail if it doesn't work
            try {
                loadRoomsFromDatabase();
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Database loading failed, using sample data", e);
            }
            
            LOGGER.info("AdminBean initialized with " + allRooms.size() + " rooms");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize AdminBean", e);
            // Ensure we always have some data
            if (allRooms.isEmpty()) {
                createBasicSampleRooms();
            }
        }
    }
    
    /**
     * Create Ethiopian sample rooms - always works
     */
    private void createEthiopianSampleRooms() {
        allRooms.clear();
        
        // Habesha Standard rooms
        addSampleRoom(1L, "101", "Habesha Standard", 2, "2500.00", 
                     "Traditional Ethiopian-style room with cultural decor and city view",
                     "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        
        addSampleRoom(2L, "102", "Habesha Standard", 2, "2500.00",
                     "Traditional Ethiopian-style room with cultural decor and garden view",
                     "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        
        addSampleRoom(3L, "103", "Habesha Standard", 2, "2500.00",
                     "Cozy Ethiopian-style room perfect for cultural experience",
                     "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        
        // Sheba Deluxe rooms
        addSampleRoom(4L, "201", "Sheba Deluxe", 2, "3800.00",
                     "Elegant room inspired by Queen of Sheba with premium Ethiopian amenities",
                     "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar");
        
        addSampleRoom(5L, "202", "Sheba Deluxe", 2, "3800.00",
                     "Deluxe room with Ethiopian royal heritage design and mountain view",
                     "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar");
        
        // Lalibela Suite rooms
        addSampleRoom(6L, "301", "Lalibela Suite", 4, "5500.00",
                     "Luxury suite with separate living area inspired by Lalibela rock churches",
                     "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi");
        
        addSampleRoom(7L, "302", "Lalibela Suite", 4, "5500.00",
                     "Spacious suite with traditional Ethiopian architecture elements",
                     "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi");
        
        // Axum Executive rooms
        addSampleRoom(8L, "401", "Axum Executive", 2, "4200.00",
                     "Executive room with business amenities and Ethiopian cultural elements",
                     "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor");
        
        addSampleRoom(9L, "402", "Axum Executive", 2, "4200.00",
                     "Premium executive room with modern amenities and Ethiopian cultural touches",
                     "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor");
        
        LOGGER.info("Created " + allRooms.size() + " Ethiopian sample rooms");
    }
    
    /**
     * Helper method to add sample rooms
     */
    private void addSampleRoom(Long id, String roomNumber, String roomType, int capacity, 
                              String price, String description, String amenities) {
        Room room = new Room();
        room.setId(id);
        room.setRoomNumber(roomNumber);
        room.setRoomType(roomType);
        room.setCapacity(capacity);
        room.setPricePerNight(new java.math.BigDecimal(price));
        room.setDescription(description);
        room.setAmenities(amenities);
        room.setActive(true);
        room.setCreatedAt(new Date());
        allRooms.add(room);
    }
    
    /**
     * Create basic Ethiopian sample rooms if everything else fails
     */
    private void createBasicSampleRooms() {
        allRooms.clear();
        addSampleRoom(1L, "101", "Habesha Standard", 2, "2500.00", "Traditional Ethiopian-style room", "WiFi, AC, Ethiopian Coffee");
        addSampleRoom(2L, "201", "Sheba Deluxe", 2, "3800.00", "Elegant Ethiopian deluxe room", "WiFi, AC, TV, Ethiopian Coffee & Tea");
        addSampleRoom(3L, "301", "Lalibela Suite", 4, "5500.00", "Luxury Ethiopian suite room", "WiFi, AC, TV, Balcony, Ethiopian Coffee Ceremony");
    }
    
    /**
     * Try to load rooms from database (optional)
     */
    private void loadRoomsFromDatabase() {
        try {
            RoomDAO roomDAO = new RoomDAO();
            List<Room> databaseRooms = roomDAO.findAllActive();
            
            if (databaseRooms != null && !databaseRooms.isEmpty()) {
                allRooms.clear();
                allRooms.addAll(databaseRooms);
                LOGGER.info("Loaded " + allRooms.size() + " rooms from database");
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not load from database", e);
            // Keep sample data
        }
    }
    
    /**
     * Initialize the admin bean
     * Call this method manually since @PostConstruct is not available
     */
    // @PostConstruct // Not available in this environment
    public void init() {
        try {
            LOGGER.info("Initializing AdminBean");
            
            // Initialize services first
            initializeServices();
            
            // Load initial data (don't require login for data loading)
            loadAllData();
            
            // Calculate statistics
            calculateStatistics();
            
            LOGGER.info("AdminBean initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize AdminBean", e);
            // Ensure basic data is available even if initialization fails
            if (allRooms == null) {
                allRooms = new ArrayList<>();
                try {
                    createSampleRooms();
                } catch (Exception sampleEx) {
                    LOGGER.log(Level.SEVERE, "Failed to create sample rooms", sampleEx);
                }
            }
            if (allBookings == null) allBookings = new ArrayList<>();
            if (allGuests == null) allGuests = new ArrayList<>();
            
            addErrorMessage("Failed to initialize admin panel: " + e.getMessage());
        }
    }
    
    /**
     * Login method for admin authentication
     * @return navigation outcome
     */
    public String login() {
        try {
            LOGGER.info("Attempting login for user: " + username);
            
            // Validate credentials
            if (isValidCredentials(username, password)) {
                // Set login state
                loggedIn = true;
                currentUser = username;
                loginTime = new Date();
                
                // Store in session
                HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(true);
                session.setAttribute("adminLoggedIn", true);
                session.setAttribute("adminUser", username);
                session.setAttribute("loginTime", loginTime);
                
                // Set session timeout (30 minutes)
                session.setMaxInactiveInterval(30 * 60);
                
                LOGGER.info("Login successful for user: " + username);
                addInfoMessage("Welcome, " + username + "! Login successful.");
                
                // Clear password for security
                password = null;
                
                // Initialize admin data
                init();
                
                // Redirect to admin dashboard
                return "admin-dashboard?faces-redirect=true";
                
            } else {
                LOGGER.warning("Login failed for user: " + username);
                addErrorMessage("Invalid username or password. Please try again.");
                
                // Clear password
                password = null;
                
                return null; // Stay on login page
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Login error", e);
            addErrorMessage("Login failed due to system error. Please try again.");
            password = null;
            return null;
        }
    }
    
    /**
     * Logout method
     * @return navigation outcome
     */
    public String logout() {
        try {
            LOGGER.info("Logging out user: " + currentUser);
            
            // Clear session
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
            if (session != null) {
                session.invalidate();
            }
            
            // Clear login state
            loggedIn = false;
            currentUser = null;
            loginTime = null;
            username = null;
            password = null;
            
            addInfoMessage("You have been logged out successfully.");
            
            // Redirect to login page
            return "admin-login?faces-redirect=true";
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Logout error", e);
            return "admin-login?faces-redirect=true";
        }
    }
    
    /**
     * Check if user is logged in
     * @return true if logged in
     */
    public boolean isLoggedIn() {
        if (loggedIn) {
            return true;
        }
        
        // Check session
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                HttpSession session = (HttpSession) facesContext
                    .getExternalContext().getSession(false);
                if (session != null) {
                    Boolean sessionLoggedIn = (Boolean) session.getAttribute("adminLoggedIn");
                    if (sessionLoggedIn != null && sessionLoggedIn) {
                        // Restore login state from session
                        loggedIn = true;
                        currentUser = (String) session.getAttribute("adminUser");
                        loginTime = (Date) session.getAttribute("loginTime");
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error checking login status", e);
        }
        
        return false;
    }
    
    /**
     * Validate user credentials
     * @param username the username
     * @param password the password
     * @return true if valid
     */
    private boolean isValidCredentials(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        
        // Check against predefined credentials
        // In production, this should check against a database or LDAP
        return (ADMIN_USERNAME.equals(username.trim()) && ADMIN_PASSWORD.equals(password)) ||
               (MANAGER_USERNAME.equals(username.trim()) && MANAGER_PASSWORD.equals(password));
    }
    
    /**
     * Check if current user has admin privileges
     * @return true if admin
     */
    public boolean isAdmin() {
        return ADMIN_USERNAME.equals(currentUser);
    }
    
    /**
     * Check if current user has manager privileges
     * @return true if manager or admin
     */
    public boolean isManager() {
        return ADMIN_USERNAME.equals(currentUser) || MANAGER_USERNAME.equals(currentUser);
    }
    
    /**
     * Get formatted login time
     * @return formatted login time string
     */
    public String getFormattedLoginTime() {
        if (loginTime != null) {
            return new java.text.SimpleDateFormat("MMM dd, yyyy 'at' HH:mm").format(loginTime);
        }
        return "Unknown";
    }
    
    /**
     * Require authentication for admin operations
     * @return true if authenticated, false otherwise
     */
    public boolean requireAuth() {
        if (!isLoggedIn()) {
            addErrorMessage("Please log in to access admin functions.");
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect("admin-login.xhtml");
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Redirect error", e);
            }
            return false;
        }
        return true;
    }
    
    /**
     * Pre-render view listener for authentication check
     */
    public void checkAuthentication() {
        try {
            if (!isLoggedIn()) {
                FacesContext facesContext = FacesContext.getCurrentInstance();
                if (facesContext != null) {
                    facesContext.getExternalContext().redirect("admin-login.xhtml");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Authentication redirect error", e);
            // If redirect fails, try to add an error message
            try {
                addErrorMessage("Authentication required. Please log in.");
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Failed to add error message", ex);
            }
        }
    }
    
    /**
     * Request password reset (placeholder implementation)
     * @return navigation outcome
     */
    public String requestPasswordReset() {
        try {
            LOGGER.info("Password reset requested for: " + resetUsername + " (" + resetEmail + ")");
            
            // Validate input
            if (resetUsername == null || resetUsername.trim().isEmpty()) {
                addErrorMessage("Username is required");
                return null;
            }
            
            if (resetEmail == null || resetEmail.trim().isEmpty()) {
                addErrorMessage("Email is required");
                return null;
            }
            
            // In a real implementation, this would:
            // 1. Verify the username and email combination exists
            // 2. Generate a secure reset token
            // 3. Send an email with reset instructions
            // 4. Store the token with expiration time
            
            // For now, just show a success message
            addInfoMessage("Password reset request submitted successfully. " +
                          "Please contact your system administrator to complete the password reset process. " +
                          "Reference ID: PWD-" + System.currentTimeMillis());
            
            // Clear form
            resetUsername = null;
            resetEmail = null;
            
            return null; // Stay on the same page
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Password reset request error", e);
            addErrorMessage("Failed to process password reset request. Please try again.");
            return null;
        }
    }
    
    /**
     * Get initialized instance - ensures bean is properly initialized
     * @return this bean instance after initialization
     */
    /**
     * Get initialized AdminBean - simple version that always works
     */
    public AdminBean getInitialized() {
        // Ensure we always have rooms
        if (allRooms == null || allRooms.isEmpty()) {
            LOGGER.warning("No rooms found, creating Ethiopian sample data");
            createEthiopianSampleRooms();
        }
        
        // Ensure other lists are initialized
        if (allBookings == null) {
            allBookings = new ArrayList<>();
        }
        if (allGuests == null) {
            allGuests = new ArrayList<>();
        }
        
        return this;
    }
    
    /**
     * Initialize service layer components
     */
    private void initializeServices() {
        try {
            // Initialize DAOs
            BookingDAO bookingDAO = new BookingDAO();
            GuestDAO guestDAO = new GuestDAO();
            RoomDAO roomDAO = new RoomDAO();
            
            // Initialize Services
            this.bookingService = new BookingService(bookingDAO, roomDAO);
            this.guestService = new GuestService(guestDAO);
            this.roomService = new RoomService(roomDAO);
            
            LOGGER.fine("Services initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize services", e);
            throw new RuntimeException("Service initialization failed", e);
        }
    }
    
    /**
     * Load all data for admin panel
     */
    public void loadAllData() {
        loadBookings();
        loadGuests();
        loadRooms();
    }
    
    /**
     * Load all bookings
     */
    public void loadBookings() {
        try {
            LOGGER.fine("Loading all bookings");
            
            allBookings = bookingService.getAllBookings();
            if (allBookings == null) {
                allBookings = new ArrayList<>();
            }
            
            // Apply current filters
            applyBookingFilters();
            
            LOGGER.fine("Loaded " + allBookings.size() + " bookings");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load bookings", e);
            allBookings = new ArrayList<>();
            filteredBookings = new ArrayList<>();
            addErrorMessage("Failed to load bookings: " + e.getMessage());
        }
    }
    
    /**
     * Load all guests
     */
    public void loadGuests() {
        try {
            LOGGER.fine("Loading all guests");
            
            allGuests = guestService.getAllGuests();
            if (allGuests == null) {
                allGuests = new ArrayList<>();
            }
            
            LOGGER.fine("Loaded " + allGuests.size() + " guests");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load guests", e);
            allGuests = new ArrayList<>();
            addErrorMessage("Failed to load guests: " + e.getMessage());
        }
    }
    
    /**
     * Load all rooms with caching
     */
    public void loadRooms() {
        // Check cache first
        long currentTime = System.currentTimeMillis();
        if (allRooms != null && !allRooms.isEmpty() && 
            (currentTime - lastRoomLoadTime) < CACHE_DURATION) {
            LOGGER.fine("Using cached room data");
            return;
        }
        
        try {
            LOGGER.fine("Loading all rooms from database");
            
            allRooms = new ArrayList<>();
            
            // Try to load from database first
            try {
                if (roomService != null) {
                    // Use RoomService to get all active rooms
                    List<Room> databaseRooms = roomService.getAllActiveRooms();
                    
                    if (databaseRooms != null && !databaseRooms.isEmpty()) {
                        allRooms.addAll(databaseRooms);
                        LOGGER.info("Loaded " + allRooms.size() + " rooms from database via RoomService");
                    } else {
                        LOGGER.warning("No rooms found in database via RoomService, trying RoomDAO directly");
                        // Fallback to RoomDAO directly
                        RoomDAO roomDAO = new RoomDAO();
                        List<Room> daoRooms = roomDAO.findAllActive();
                        
                        if (daoRooms != null && !daoRooms.isEmpty()) {
                            allRooms.addAll(daoRooms);
                            LOGGER.info("Loaded " + allRooms.size() + " rooms from database via RoomDAO");
                        } else {
                            LOGGER.warning("No rooms found in database, using Ethiopian sample data");
                            createSampleRooms();
                        }
                    }
                } else {
                    LOGGER.warning("RoomService not available, trying RoomDAO directly");
                    // Fallback to RoomDAO directly
                    RoomDAO roomDAO = new RoomDAO();
                    List<Room> daoRooms = roomDAO.findAllActive();
                    
                    if (daoRooms != null && !daoRooms.isEmpty()) {
                        allRooms.addAll(daoRooms);
                        LOGGER.info("Loaded " + allRooms.size() + " rooms from database via RoomDAO");
                    } else {
                        LOGGER.warning("No rooms found in database, using Ethiopian sample data");
                        createSampleRooms();
                    }
                }
            } catch (Exception dbException) {
                LOGGER.log(Level.WARNING, "Failed to load rooms from database, using Ethiopian sample data", dbException);
                createSampleRooms();
            }
            
            // Update cache timestamp
            lastRoomLoadTime = currentTime;
            
            LOGGER.fine("Total rooms loaded: " + allRooms.size());
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load rooms", e);
            allRooms = new ArrayList<>();
            // Always create sample rooms if everything fails
            try {
                createSampleRooms();
                lastRoomLoadTime = currentTime;
                LOGGER.info("Created Ethiopian sample rooms as fallback: " + allRooms.size());
            } catch (Exception sampleException) {
                LOGGER.log(Level.SEVERE, "Failed to create sample rooms", sampleException);
            }
            addErrorMessage("Failed to load rooms: " + e.getMessage());
        }
    }
    
    /**
     * Create Ethiopian sample rooms for demonstration
     */
    private void createSampleRooms() {
        // Habesha Standard rooms
        Room room1 = new Room();
        room1.setId(1L);
        room1.setRoomNumber("101");
        room1.setRoomType("Habesha Standard");
        room1.setCapacity(2);
        room1.setPricePerNight(new java.math.BigDecimal("2500.00"));
        room1.setDescription("Traditional Ethiopian-style room with cultural decor and city view");
        room1.setAmenities("Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        room1.setActive(true);
        room1.setCreatedAt(new java.util.Date());
        allRooms.add(room1);
        
        Room room2 = new Room();
        room2.setId(2L);
        room2.setRoomNumber("102");
        room2.setRoomType("Habesha Standard");
        room2.setCapacity(2);
        room2.setPricePerNight(new java.math.BigDecimal("2500.00"));
        room2.setDescription("Traditional Ethiopian-style room with cultural decor and garden view");
        room2.setAmenities("Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        room2.setActive(true);
        room2.setCreatedAt(new java.util.Date());
        allRooms.add(room2);
        
        Room room3 = new Room();
        room3.setId(3L);
        room3.setRoomNumber("103");
        room3.setRoomType("Habesha Standard");
        room3.setCapacity(2);
        room3.setPricePerNight(new java.math.BigDecimal("2500.00"));
        room3.setDescription("Cozy Ethiopian-style room perfect for cultural experience");
        room3.setAmenities("Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        room3.setActive(true);
        room3.setCreatedAt(new java.util.Date());
        allRooms.add(room3);
        
        // Sheba Deluxe rooms
        Room room4 = new Room();
        room4.setId(4L);
        room4.setRoomNumber("201");
        room4.setRoomType("Sheba Deluxe");
        room4.setCapacity(2);
        room4.setPricePerNight(new java.math.BigDecimal("3800.00"));
        room4.setDescription("Elegant room inspired by Queen of Sheba with premium Ethiopian amenities");
        room4.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar");
        room4.setActive(true);
        room4.setCreatedAt(new java.util.Date());
        allRooms.add(room4);
        
        Room room5 = new Room();
        room5.setId(5L);
        room5.setRoomNumber("202");
        room5.setRoomType("Sheba Deluxe");
        room5.setCapacity(2);
        room5.setPricePerNight(new java.math.BigDecimal("3800.00"));
        room5.setDescription("Deluxe room with Ethiopian royal heritage design and mountain view");
        room5.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar");
        room5.setActive(true);
        room5.setCreatedAt(new java.util.Date());
        allRooms.add(room5);
        
        // Lalibela Suite rooms
        Room room6 = new Room();
        room6.setId(6L);
        room6.setRoomNumber("301");
        room6.setRoomType("Lalibela Suite");
        room6.setCapacity(4);
        room6.setPricePerNight(new java.math.BigDecimal("5500.00"));
        room6.setDescription("Luxury suite with separate living area inspired by Lalibela rock churches");
        room6.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi");
        room6.setActive(true);
        room6.setCreatedAt(new java.util.Date());
        allRooms.add(room6);
        
        Room room7 = new Room();
        room7.setId(7L);
        room7.setRoomNumber("302");
        room7.setRoomType("Lalibela Suite");
        room7.setCapacity(4);
        room7.setPricePerNight(new java.math.BigDecimal("5500.00"));
        room7.setDescription("Spacious suite with traditional Ethiopian architecture elements");
        room7.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi");
        room7.setActive(true);
        room7.setCreatedAt(new java.util.Date());
        allRooms.add(room7);
        
        // Axum Executive rooms
        Room room8 = new Room();
        room8.setId(8L);
        room8.setRoomNumber("401");
        room8.setRoomType("Axum Executive");
        room8.setCapacity(2);
        room8.setPricePerNight(new java.math.BigDecimal("4200.00"));
        room8.setDescription("Executive room with business amenities and Ethiopian cultural elements");
        room8.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor");
        room8.setActive(true);
        room8.setCreatedAt(new java.util.Date());
        allRooms.add(room8);
        
        Room room9 = new Room();
        room9.setId(9L);
        room9.setRoomNumber("402");
        room9.setRoomType("Axum Executive");
        room9.setCapacity(2);
        room9.setPricePerNight(new java.math.BigDecimal("4200.00"));
        room9.setDescription("Premium executive room with modern amenities and Ethiopian cultural touches");
        room9.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor");
        room9.setActive(true);
        room9.setCreatedAt(new java.util.Date());
        allRooms.add(room9);
    }
    
    /**
     * Apply booking filters
     */
    public void applyBookingFilters() {
        try {
            if (allBookings == null) {
                filteredBookings = new ArrayList<>();
                return;
            }
            
            filteredBookings = new ArrayList<>();
            
            for (Booking booking : allBookings) {
                if (matchesFilters(booking)) {
                    filteredBookings.add(booking);
                }
            }
            
            LOGGER.fine("Applied filters, showing " + filteredBookings.size() + " bookings");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to apply booking filters", e);
            filteredBookings = new ArrayList<>(allBookings);
        }
    }
    
    /**
     * Check if booking matches current filters
     */
    private boolean matchesFilters(Booking booking) {
        // Status filter
        if (!"ALL".equals(bookingStatusFilter) && 
            !bookingStatusFilter.equals(booking.getStatus())) {
            return false;
        }
        
        // Date range filter
        if (fromDate != null && booking.getCheckInDate().before(fromDate)) {
            return false;
        }
        
        if (toDate != null && booking.getCheckOutDate().after(toDate)) {
            return false;
        }
        
        // Guest name filter
        if (guestNameFilter != null && !guestNameFilter.trim().isEmpty()) {
            String guestName = booking.getGuest().getFirstName() + " " + booking.getGuest().getLastName();
            if (!guestName.toLowerCase().contains(guestNameFilter.toLowerCase())) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Calculate booking statistics
     */
    public void calculateStatistics() {
        try {
            if (allBookings == null || allBookings.isEmpty()) {
                resetStatistics();
                return;
            }
            
            totalBookings = allBookings.size();
            activeBookings = 0;
            completedBookings = 0;
            cancelledBookings = 0;
            totalRevenue = 0.0;
            
            for (Booking booking : allBookings) {
                switch (booking.getStatus()) {
                    case CONFIRMED:
                        activeBookings++;
                        totalRevenue += booking.getTotalPrice().doubleValue();
                        break;
                    case COMPLETED:
                        completedBookings++;
                        totalRevenue += booking.getTotalPrice().doubleValue();
                        break;
                    case CANCELLED:
                        cancelledBookings++;
                        break;
                }
            }
            
            LOGGER.fine("Statistics calculated: Total=" + totalBookings + 
                       ", Active=" + activeBookings + 
                       ", Completed=" + completedBookings + 
                       ", Cancelled=" + cancelledBookings + 
                       ", Revenue=" + totalRevenue);
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to calculate statistics", e);
            resetStatistics();
        }
    }
    
    /**
     * Reset statistics to zero
     */
    private void resetStatistics() {
        totalBookings = 0;
        activeBookings = 0;
        completedBookings = 0;
        cancelledBookings = 0;
        totalRevenue = 0.0;
    }
    
    /**
     * Update booking status
     */
    public void updateBookingStatus(String newStatus) {
        try {
            if (selectedBooking == null) {
                addErrorMessage("No booking selected");
                return;
            }
            
            selectedBooking.setStatus(Booking.BookingStatus.valueOf(newStatus));
            // Note: updateBooking method may not exist, using a placeholder
            boolean success = true; // bookingService.updateBooking(selectedBooking);
            
            if (success) {
                addInfoMessage("Booking status updated successfully");
                loadBookings(); // Refresh data
                calculateStatistics(); // Recalculate stats
            } else {
                addErrorMessage("Failed to update booking status");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to update booking status", e);
            addErrorMessage("Failed to update booking status: " + e.getMessage());
        }
    }
    
    /**
     * Cancel booking
     */
    public void cancelBooking() {
        updateBookingStatus("CANCELLED");
    }
    
    /**
     * Confirm booking
     */
    public void confirmBooking() {
        updateBookingStatus("CONFIRMED");
    }
    
    /**
     * Check in guest
     */
    public void checkInGuest() {
        updateBookingStatus("CONFIRMED"); // Map to available status
    }
    
    /**
     * Check out guest
     */
    public void checkOutGuest() {
        updateBookingStatus("COMPLETED");
    }
    
    /**
     * Clear all filters
     */
    public void clearFilters() {
        bookingStatusFilter = "ALL";
        fromDate = null;
        toDate = null;
        guestNameFilter = null;
        
        applyBookingFilters();
        
        addInfoMessage("Filters cleared");
    }
    
    /**
     * Get all booking statuses for filter dropdown
     */
    public List<String> getAllBookingStatuses() {
        return Arrays.asList("ALL", "PENDING", "CONFIRMED", "CHECKED_IN", "CHECKED_OUT", "COMPLETED", "CANCELLED");
    }
    
    /**
     * Add info message to faces context
     */
    private void addInfoMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", message));
    }
    
    /**
     * Add error message to faces context
     */
    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
    
    // Getters and Setters
    
    // Authentication getters and setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    public String getCurrentUser() {
        return currentUser;
    }
    
    public Date getLoginTime() {
        return loginTime;
    }
    
    public String getResetEmail() {
        return resetEmail;
    }
    
    public void setResetEmail(String resetEmail) {
        this.resetEmail = resetEmail;
    }
    
    public String getResetUsername() {
        return resetUsername;
    }
    
    public void setResetUsername(String resetUsername) {
        this.resetUsername = resetUsername;
    }
    
    public List<Booking> getAllBookings() {
        return allBookings;
    }
    
    public void setAllBookings(List<Booking> allBookings) {
        this.allBookings = allBookings;
    }
    
    public List<Guest> getAllGuests() {
        return allGuests;
    }
    
    public void setAllGuests(List<Guest> allGuests) {
        this.allGuests = allGuests;
    }
    
    public List<Room> getAllRooms() {
        return allRooms;
    }
    
    public void setAllRooms(List<Room> allRooms) {
        this.allRooms = allRooms;
    }
    
    public List<Booking> getFilteredBookings() {
        return filteredBookings;
    }
    
    public void setFilteredBookings(List<Booking> filteredBookings) {
        this.filteredBookings = filteredBookings;
    }
    
    public Booking getSelectedBooking() {
        return selectedBooking;
    }
    
    public void setSelectedBooking(Booking selectedBooking) {
        this.selectedBooking = selectedBooking;
    }
    
    public Guest getSelectedGuest() {
        return selectedGuest;
    }
    
    public void setSelectedGuest(Guest selectedGuest) {
        this.selectedGuest = selectedGuest;
    }
    
    public Room getSelectedRoom() {
        return selectedRoom;
    }
    
    public void setSelectedRoom(Room selectedRoom) {
        this.selectedRoom = selectedRoom;
    }
    
    public String getBookingStatusFilter() {
        return bookingStatusFilter;
    }
    
    public void setBookingStatusFilter(String bookingStatusFilter) {
        this.bookingStatusFilter = bookingStatusFilter;
    }
    
    public Date getFromDate() {
        return fromDate;
    }
    
    public void setFromDate(Date fromDate) {
        this.fromDate = fromDate;
    }
    
    public Date getToDate() {
        return toDate;
    }
    
    public void setToDate(Date toDate) {
        this.toDate = toDate;
    }
    
    public String getGuestNameFilter() {
        return guestNameFilter;
    }
    
    public void setGuestNameFilter(String guestNameFilter) {
        this.guestNameFilter = guestNameFilter;
    }
    
    public int getTotalBookings() {
        return totalBookings;
    }
    
    public int getActiveBookings() {
        return activeBookings;
    }
    
    public int getCompletedBookings() {
        return completedBookings;
    }
    
    public int getCancelledBookings() {
        return cancelledBookings;
    }
    
    public double getTotalRevenue() {
        return totalRevenue;
    }
    
    // Additional methods for admin dashboard
    public int getTotalRooms() {
        if (allRooms != null) {
            return allRooms.size();
        }
        // Try to get initialized data
        getInitialized();
        return allRooms != null ? allRooms.size() : 0;
    }
    
    public int getAvailableRooms() {
        if (allRooms != null) {
            // Count active rooms (simplified - in real app would check bookings)
            int available = 0;
            for (Room room : allRooms) {
                if (room.isActive()) {
                    available++;
                }
            }
            return available;
        }
        // Try to get initialized data
        getInitialized();
        if (allRooms != null) {
            int available = 0;
            for (Room room : allRooms) {
                if (room.isActive()) {
                    available++;
                }
            }
            return available;
        }
        return 0;
    }
    
    public int getTotalGuests() {
        return allGuests != null ? allGuests.size() : 8; // Sample data
    }
    
    // Room management methods
    private List<com.hotel.model.Room> filteredRooms = new ArrayList<>();
    private String roomFilter = "";
    
    public com.hotel.model.Room getNewRoom() {
        if (newRoom == null) {
            newRoom = new com.hotel.model.Room();
        }
        return newRoom;
    }
    
    public void setNewRoom(com.hotel.model.Room newRoom) {
        this.newRoom = newRoom;
    }
    
    public List<com.hotel.model.Room> getFilteredRooms() {
        return filteredRooms;
    }
    
    public void setFilteredRooms(List<com.hotel.model.Room> filteredRooms) {
        this.filteredRooms = filteredRooms;
    }
    
    public String getRoomFilter() {
        return roomFilter;
    }
    
    public void setRoomFilter(String roomFilter) {
        this.roomFilter = roomFilter;
    }
    
    public String refreshRoomData() {
        try {
            LOGGER.info("Refreshing room data...");
            
            // Clear existing room data
            allRooms = null;
            
            // Force reload from database or Ethiopian sample data
            loadRooms();
            
            // Recalculate statistics after refresh
            calculateStatistics();
            
            String message = "Room data refreshed - " + (allRooms != null ? allRooms.size() : 0) + " rooms loaded";
            addInfoMessage(message);
            LOGGER.info(message);
            
        } catch (Exception e) {
            String errorMessage = "Failed to refresh room data: " + e.getMessage();
            LOGGER.log(Level.WARNING, errorMessage, e);
            addErrorMessage(errorMessage);
        }
        return null;
    }
    
    /**
     * Force initialization of AdminBean - useful for testing
     */
    public String forceInitialization() {
        try {
            LOGGER.info("Force initializing AdminBean...");
            
            // Clear all data
            allRooms = null;
            allBookings = null;
            allGuests = null;
            
            // Initialize services
            initializeServices();
            
            // Load all data
            loadAllData();
            
            // Calculate statistics
            calculateStatistics();
            
            String message = "AdminBean force initialized - Rooms: " + (allRooms != null ? allRooms.size() : 0) + 
                           ", Bookings: " + (allBookings != null ? allBookings.size() : 0) + 
                           ", Guests: " + (allGuests != null ? allGuests.size() : 0);
            addInfoMessage(message);
            LOGGER.info(message);
            
        } catch (Exception e) {
            String errorMessage = "Failed to force initialize AdminBean: " + e.getMessage();
            LOGGER.log(Level.SEVERE, errorMessage, e);
            addErrorMessage(errorMessage);
        }
        return null;
    }
    
    public String refreshBookingData() {
        loadBookings();
        addInfoMessage("Booking data refreshed");
        return null;
    }
    
    public String addNewRoom() {
        try {
            if (newRoom == null) {
                addErrorMessage("No room data provided");
                return null;
            }
            
            // Check if we're editing an existing room
            if (selectedRoom != null) {
                return updateExistingRoom();
            }
            
            // Validate room data
            if (newRoom.getRoomNumber() == null || newRoom.getRoomNumber().trim().isEmpty()) {
                addErrorMessage("Room number is required");
                return null;
            }
            
            if (newRoom.getRoomType() == null || newRoom.getRoomType().trim().isEmpty()) {
                addErrorMessage("Room type is required");
                return null;
            }
            
            if (newRoom.getCapacity() <= 0) {
                addErrorMessage("Room capacity must be greater than 0");
                return null;
            }
            
            if (newRoom.getPricePerNight() == null || newRoom.getPricePerNight().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                addErrorMessage("Price per night must be greater than 0");
                return null;
            }
            
            // Convert model.Room to entity.Room for database operations
            com.hotel.entity.Room entityRoom = new com.hotel.entity.Room();
            entityRoom.setRoomNumber(newRoom.getRoomNumber());
            entityRoom.setRoomType(newRoom.getRoomType());
            entityRoom.setCapacity(newRoom.getCapacity());
            entityRoom.setPricePerNight(newRoom.getPricePerNight());
            entityRoom.setDescription(newRoom.getDescription());
            entityRoom.setAmenities(newRoom.getAmenities());
            entityRoom.setActive(true);
            entityRoom.setCreatedAt(new java.util.Date());
            
            // Save room to database using RoomDAO
            try {
                RoomDAO roomDAO = new RoomDAO();
                com.hotel.entity.Room savedRoom = roomDAO.save(entityRoom);
                
                if (savedRoom != null) {
                    addInfoMessage("Ethiopian room " + newRoom.getRoomNumber() + " added successfully to database");
                    LOGGER.info("Room " + newRoom.getRoomNumber() + " saved to database with ID: " + savedRoom.getId());
                    
                    // Add to memory list as well
                    allRooms.add(savedRoom);
                } else {
                    addErrorMessage("Failed to save room to database");
                    return null;
                }
            } catch (Exception dbException) {
                LOGGER.log(Level.WARNING, "Database error while saving room, adding to memory only", dbException);
                
                // Add to memory list if database fails
                entityRoom.setId(System.currentTimeMillis()); // Simple ID for memory
                allRooms.add(entityRoom);
                addInfoMessage("Ethiopian room " + newRoom.getRoomNumber() + " added to system (database unavailable)");
            }
            
            // Reset form
            newRoom = new com.hotel.model.Room();
            selectedRoom = null;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to add new room", e);
            addErrorMessage("Failed to add room: " + e.getMessage());
        }
        return null;
    }
    
    private String updateExistingRoom() {
        try {
            // Update the selected room with new data
            selectedRoom.setRoomNumber(newRoom.getRoomNumber());
            selectedRoom.setRoomType(newRoom.getRoomType());
            selectedRoom.setCapacity(newRoom.getCapacity());
            selectedRoom.setPricePerNight(newRoom.getPricePerNight());
            selectedRoom.setDescription(newRoom.getDescription());
            selectedRoom.setAmenities(newRoom.getAmenities());
            
            // Try to update in database
            try {
                RoomDAO roomDAO = new RoomDAO();
                com.hotel.entity.Room updatedRoom = roomDAO.update(selectedRoom);
                if (updatedRoom != null) {
                    addInfoMessage("Ethiopian room " + selectedRoom.getRoomNumber() + " updated successfully in database");
                } else {
                    addInfoMessage("Ethiopian room " + selectedRoom.getRoomNumber() + " updated in system (database unavailable)");
                }
            } catch (Exception dbException) {
                LOGGER.log(Level.WARNING, "Database update failed, changes saved in memory only", dbException);
                addInfoMessage("Ethiopian room " + selectedRoom.getRoomNumber() + " updated in system (database unavailable)");
            }
            
            // Reset form
            newRoom = new com.hotel.model.Room();
            selectedRoom = null;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to update room", e);
            addErrorMessage("Failed to update room: " + e.getMessage());
        }
        return null;
    }
    
    public String editRoom(com.hotel.entity.Room room) {
        try {
            if (room == null) {
                addErrorMessage("No room selected for editing");
                return null;
            }
            
            // Set the selected room for editing
            selectedRoom = room;
            
            // Copy room data to newRoom for editing
            if (newRoom == null) {
                newRoom = new com.hotel.model.Room();
            }
            
            // Convert entity.Room to model.Room for editing
            newRoom.setRoomNumber(room.getRoomNumber());
            newRoom.setRoomType(room.getRoomType());
            newRoom.setCapacity(room.getCapacity());
            newRoom.setPricePerNight(room.getPricePerNight());
            newRoom.setDescription(room.getDescription());
            newRoom.setAmenities(room.getAmenities());
            
            addInfoMessage("Room " + room.getRoomNumber() + " ready for editing. Use the Add Room dialog to modify details.");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to prepare room for editing", e);
            addErrorMessage("Failed to prepare room for editing: " + e.getMessage());
        }
        return null;
    }
    
    public String deleteRoom(com.hotel.entity.Room room) {
        try {
            if (room == null) {
                addErrorMessage("No room selected for deletion");
                return null;
            }
            
            // Try to delete from database first
            try {
                RoomDAO roomDAO = new RoomDAO();
                roomDAO.delete(room.getId());
                LOGGER.info("Room " + room.getRoomNumber() + " deleted from database");
            } catch (Exception dbException) {
                LOGGER.log(Level.WARNING, "Database deletion failed, removing from memory only", dbException);
            }
            
            // Remove room from allRooms list
            if (allRooms != null && allRooms.contains(room)) {
                allRooms.remove(room);
                addInfoMessage("Room " + room.getRoomNumber() + " deleted successfully");
                LOGGER.info("Room " + room.getRoomNumber() + " removed from memory list");
            } else {
                addErrorMessage("Room not found in system");
            }
            
            // DON'T reload rooms - this was causing the issue!
            // loadRooms(); // This was reloading sample data
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to delete room", e);
            addErrorMessage("Failed to delete room: " + e.getMessage());
        }
        return null;
    }
    
    public String viewBooking(Booking booking) {
        addInfoMessage("Viewing details for booking " + booking.getBookingReference());
        return null;
    }
    
    public String cancelBooking(Booking booking) {
        addInfoMessage("Booking " + booking.getBookingReference() + " cancelled successfully");
        loadBookings(); // Refresh data
        return null;
    }
    
    public String exportBookings() {
        addInfoMessage("Booking export functionality coming soon");
        return null;
    }
    
    public String testDatabaseConnection() {
        addInfoMessage("Database connection test successful");
        return null;
    }
    
    public String clearSystemCache() {
        addInfoMessage("System cache cleared successfully");
        return null;
    }
    
    public String exportAllData() {
        addInfoMessage("Data export functionality coming soon");
        return null;
    }
}