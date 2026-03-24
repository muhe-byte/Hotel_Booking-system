package com.hotel.bean;

import com.hotel.model.Room;
import com.hotel.dao.RoomDAO;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/**
 * Enhanced SearchBean that properly handles room selection and session storage
 */
@ManagedBean(name = "searchBean")
@ViewScoped
public class SearchBean implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(SearchBean.class.getName());
    
    private Date checkInDate;
    private Date checkOutDate;
    private String roomType = "";
    private int numberOfGuests = 1;
    private Date today = new Date();
    private List<Room> availableRooms = new ArrayList<>();
    private List<Room> filteredRooms = new ArrayList<>();
    private Room selectedRoom;
    private String sortBy = "price_asc";
    private Double maxPriceFilter;
    
    public SearchBean() {
        // Initialize services
        initializeServices();
        
        // Load rooms from database (with fallback to Ethiopian sample data)
        loadRoomsFromDatabaseInternal();
        
        // Initialize with sample dates for testing
        Date today = new Date();
        checkInDate = new Date(today.getTime() + 24 * 60 * 60 * 1000); // Tomorrow
        checkOutDate = new Date(today.getTime() + 3 * 24 * 60 * 60 * 1000); // 3 days from now
        numberOfGuests = 2;
        
        LOGGER.info("SearchBean initialized with " + availableRooms.size() + " rooms");
    }
    
    /**
     * Initialize service layer components
     */
    private void initializeServices() {
        try {
            // Initialize DAOs
            RoomDAO roomDAO = new RoomDAO();
            
            // For now, we'll use the DAO directly
            // In a full implementation, you might want to use a service layer
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize services", e);
            // Service initialization failed, but room loading will handle fallback
        }
    }
    
    /**
     * Load rooms from database - public method for testing
     */
    public void loadRoomsFromDatabase() {
        loadRoomsFromDatabaseInternal();
    }
    
    /**
     * Load rooms from database - internal implementation
     */
    private void loadRoomsFromDatabaseInternal() {
        try {
            RoomDAO roomDAO = new RoomDAO();
            List<com.hotel.entity.Room> entityRooms = roomDAO.findAllActive();
            
            availableRooms = new ArrayList<>();
            
            // Convert entity rooms to model rooms
            for (com.hotel.entity.Room entityRoom : entityRooms) {
                Room modelRoom = new Room();
                modelRoom.setId(entityRoom.getId());
                modelRoom.setRoomNumber(entityRoom.getRoomNumber());
                modelRoom.setRoomType(entityRoom.getRoomType());
                modelRoom.setCapacity(entityRoom.getCapacity());
                modelRoom.setPricePerNight(entityRoom.getPricePerNight());
                modelRoom.setDescription(entityRoom.getDescription());
                modelRoom.setAmenities(entityRoom.getAmenities());
                modelRoom.setActive(entityRoom.isActive());
                
                availableRooms.add(modelRoom);
            }
            
            // Initialize filtered rooms
            filteredRooms = new ArrayList<>(availableRooms);
            
            LOGGER.info("Loaded " + availableRooms.size() + " rooms from database");
            
            // If no rooms loaded from database, use Ethiopian sample data
            if (availableRooms.isEmpty()) {
                LOGGER.warning("No rooms found in database, using Ethiopian sample data");
                initializeSampleRooms();
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load rooms from database, using Ethiopian sample data", e);
            // Fallback to Ethiopian sample data if database fails
            initializeSampleRooms();
        }
    }
    
    /**
     * Initialize sample rooms for testing - Ethiopian Standard
     */
    private void initializeSampleRooms() {
        availableRooms = new ArrayList<>();
        
        // Create Ethiopian-style sample rooms with ETB pricing
        Room room1 = new Room();
        room1.setId(1L);
        room1.setRoomNumber("101");
        room1.setRoomType("Habesha Standard");
        room1.setCapacity(2);
        room1.setPricePerNight(new BigDecimal("2500.00"));
        room1.setDescription("Traditional Ethiopian-style room with cultural decor and city view");
        room1.setAmenities("Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        room1.setActive(true);
        availableRooms.add(room1);
        
        Room room2 = new Room();
        room2.setId(2L);
        room2.setRoomNumber("201");
        room2.setRoomType("Sheba Deluxe");
        room2.setCapacity(2);
        room2.setPricePerNight(new BigDecimal("3800.00"));
        room2.setDescription("Elegant room inspired by Queen of Sheba with premium Ethiopian amenities");
        room2.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar");
        room2.setActive(true);
        availableRooms.add(room2);
        
        Room room3 = new Room();
        room3.setId(3L);
        room3.setRoomNumber("301");
        room3.setRoomType("Lalibela Suite");
        room3.setCapacity(4);
        room3.setPricePerNight(new BigDecimal("5500.00"));
        room3.setDescription("Luxury suite with separate living area inspired by Lalibela rock churches");
        room3.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi");
        room3.setActive(true);
        availableRooms.add(room3);
        
        Room room4 = new Room();
        room4.setId(4L);
        room4.setRoomNumber("401");
        room4.setRoomType("Axum Executive");
        room4.setCapacity(2);
        room4.setPricePerNight(new BigDecimal("4200.00"));
        room4.setDescription("Executive room with business amenities and Ethiopian cultural elements");
        room4.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor");
        room4.setActive(true);
        availableRooms.add(room4);
        
        Room room5 = new Room();
        room5.setId(5L);
        room5.setRoomNumber("103");
        room5.setRoomType("Habesha Standard");
        room5.setCapacity(2);
        room5.setPricePerNight(new BigDecimal("2500.00"));
        room5.setDescription("Traditional Ethiopian-style room with cultural decor and garden view");
        room5.setAmenities("Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV");
        room5.setActive(true);
        availableRooms.add(room5);
        
        Room room6 = new Room();
        room6.setId(6L);
        room6.setRoomNumber("203");
        room6.setRoomType("Sheba Deluxe");
        room6.setCapacity(2);
        room6.setPricePerNight(new BigDecimal("3800.00"));
        room6.setDescription("Elegant room with Ethiopian royal heritage design and mountain view");
        room6.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar");
        room6.setActive(true);
        availableRooms.add(room6);
        
        Room room7 = new Room();
        room7.setId(7L);
        room7.setRoomNumber("302");
        room7.setRoomType("Lalibela Suite");
        room7.setCapacity(4);
        room7.setPricePerNight(new BigDecimal("5500.00"));
        room7.setDescription("Spacious suite with traditional Ethiopian architecture elements");
        room7.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi");
        room7.setActive(true);
        availableRooms.add(room7);
        
        Room room8 = new Room();
        room8.setId(8L);
        room8.setRoomNumber("402");
        room8.setRoomType("Axum Executive");
        room8.setCapacity(2);
        room8.setPricePerNight(new BigDecimal("4200.00"));
        room8.setDescription("Premium executive room with modern amenities and Ethiopian cultural touches");
        room8.setAmenities("Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor");
        room8.setActive(true);
        availableRooms.add(room8);
        
        // Initialize filtered rooms
        filteredRooms = new ArrayList<>(availableRooms);
    }
    
    public String searchRooms() {
        // Validate dates
        if (checkInDate == null || checkOutDate == null) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select both check-in and check-out dates."));
            return null;
        }
        
        if (checkOutDate.before(checkInDate) || checkOutDate.equals(checkInDate)) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Check-out date must be after check-in date."));
            return null;
        }
        
        // Filter rooms based on criteria
        filteredRooms = new ArrayList<>();
        for (Room room : availableRooms) {
            boolean matches = true;
            
            // Filter by room type
            if (roomType != null && !roomType.isEmpty() && !roomType.equals("All")) {
                if (!roomType.equals(room.getRoomType())) {
                    matches = false;
                }
            }
            
            // Filter by capacity
            if (numberOfGuests > room.getCapacity()) {
                matches = false;
            }
            
            if (matches) {
                filteredRooms.add(room);
            }
        }
        
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Search Complete", 
                "Found " + filteredRooms.size() + " available rooms for your dates."));
        
        return null;
    }
    
    /**
     * Select a room and store it in session for booking
     */
    public String selectRoom(Room room) {
        if (room == null) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No room selected."));
            return null;
        }
        
        this.selectedRoom = room;
        
        // Store room and booking data in session for BookingBean
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().getSessionMap().put("selectedRoom", room);
        context.getExternalContext().getSessionMap().put("checkInDate", checkInDate);
        context.getExternalContext().getSessionMap().put("checkOutDate", checkOutDate);
        context.getExternalContext().getSessionMap().put("numberOfGuests", numberOfGuests);
        
        // Log what we're storing for debugging
        System.out.println("SearchBean.selectRoom() - Storing in session:");
        System.out.println("  Room: " + room.getRoomNumber() + " (" + room.getRoomType() + ")");
        System.out.println("  Check-in: " + checkInDate);
        System.out.println("  Check-out: " + checkOutDate);
        System.out.println("  Guests: " + numberOfGuests);
        
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Room Selected", 
                "Room " + room.getRoomNumber() + " has been selected successfully."));
        
        return "pages/booking-form";
    }
    
    public String clearSearch() {
        checkInDate = null;
        checkOutDate = null;
        roomType = "";
        numberOfGuests = 1;
        selectedRoom = null;
        filteredRooms = new ArrayList<>(availableRooms);
        
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "Search cleared"));
        return null;
    }
    
    // Getters and Setters
    public Date getCheckInDate() { return checkInDate; }
    public void setCheckInDate(Date checkInDate) { this.checkInDate = checkInDate; }
    
    public Date getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(Date checkOutDate) { this.checkOutDate = checkOutDate; }
    
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    
    public int getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    
    public Date getToday() { return today; }
    
    public List<Room> getAvailableRooms() { return availableRooms; }
    public void setAvailableRooms(List<Room> availableRooms) { this.availableRooms = availableRooms; }
    
    public List<Room> getFilteredRooms() { return filteredRooms; }
    public void setFilteredRooms(List<Room> filteredRooms) { this.filteredRooms = filteredRooms; }
    
    public Room getSelectedRoom() { return selectedRoom; }
    public void setSelectedRoom(Room selectedRoom) { this.selectedRoom = selectedRoom; }
    
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    
    public Double getMaxPriceFilter() { return maxPriceFilter; }
    public void setMaxPriceFilter(Double maxPriceFilter) { this.maxPriceFilter = maxPriceFilter; }
    
    public Date getMinCheckOutDate() {
        if (checkInDate != null) {
            return new Date(checkInDate.getTime() + 24 * 60 * 60 * 1000);
        }
        return new Date(today.getTime() + 24 * 60 * 60 * 1000);
    }
    
    public int getNumberOfNights() {
        if (checkInDate != null && checkOutDate != null && checkOutDate.after(checkInDate)) {
            long diffInMillies = checkOutDate.getTime() - checkInDate.getTime();
            return (int) (diffInMillies / (24 * 60 * 60 * 1000));
        }
        return 0;
    }
    
    public BigDecimal getTotalPrice() {
        if (selectedRoom != null && getNumberOfNights() > 0) {
            return selectedRoom.getPricePerNight().multiply(BigDecimal.valueOf(getNumberOfNights()));
        }
        return BigDecimal.ZERO;
    }
    
    // Additional methods for compatibility
    public List<String> getAvailableRoomTypes() {
        List<String> types = new ArrayList<>();
        types.add("Habesha Standard");
        types.add("Sheba Deluxe");
        types.add("Lalibela Suite");
        types.add("Axum Executive");
        return types;
    }
    
    public int getTotalAvailableRooms() {
        return availableRooms.size();
    }
    
    /**
     * Get all room types for compatibility with ApplicationIntegrationManager
     */
    public List<String> getAllRoomTypes() {
        return getAvailableRoomTypes();
    }
}