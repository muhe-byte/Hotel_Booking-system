package com.hotel.bean;

import com.hotel.entity.Room;
import com.hotel.dao.RoomDAO;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

/**
 * Simple Admin Bean focused on room management
 * Bypasses complex initialization issues
 */
@ManagedBean(name = "simpleAdminBean")
@SessionScoped
public class SimpleAdminBean implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(SimpleAdminBean.class.getName());
    
    private List<Room> rooms;
    private Room newRoom;
    private boolean dataLoaded = false;
    
    public SimpleAdminBean() {
        LOGGER.info("SimpleAdminBean constructor called");
        newRoom = new Room();
        loadRooms();
    }
    
    public void loadRooms() {
        try {
            LOGGER.info("Loading rooms...");
            rooms = new ArrayList<>();
            
            // Try database first
            try {
                RoomDAO roomDAO = new RoomDAO();
                List<Room> dbRooms = roomDAO.findAllActive();
                if (dbRooms != null && !dbRooms.isEmpty()) {
                    rooms.addAll(dbRooms);
                    LOGGER.info("Loaded " + rooms.size() + " rooms from database");
                    dataLoaded = true;
                    return;
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Database loading failed, using sample data", e);
            }
            
            // Create Ethiopian sample data
            createEthiopianSampleRooms();
            dataLoaded = true;
            LOGGER.info("Created " + rooms.size() + " Ethiopian sample rooms");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load rooms", e);
            rooms = new ArrayList<>();
            addErrorMessage("Failed to load rooms: " + e.getMessage());
        }
    }
    
    private void createEthiopianSampleRooms() {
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
    }
    
    private void addSampleRoom(Long id, String roomNumber, String roomType, int capacity, 
                              String price, String description, String amenities) {
        Room room = new Room();
        room.setId(id);
        room.setRoomNumber(roomNumber);
        room.setRoomType(roomType);
        room.setCapacity(capacity);
        room.setPricePerNight(new BigDecimal(price));
        room.setDescription(description);
        room.setAmenities(amenities);
        room.setActive(true);
        room.setCreatedAt(new Date());
        rooms.add(room);
    }
    
    public String refreshRooms() {
        LOGGER.info("Refreshing rooms...");
        dataLoaded = false;
        loadRooms();
        addInfoMessage("Rooms refreshed - " + rooms.size() + " rooms loaded");
        return null;
    }
    
    public String addRoom() {
        try {
            if (newRoom == null) {
                addErrorMessage("No room data provided");
                return null;
            }
            
            // Validate
            if (newRoom.getRoomNumber() == null || newRoom.getRoomNumber().trim().isEmpty()) {
                addErrorMessage("Room number is required");
                return null;
            }
            
            if (newRoom.getRoomType() == null || newRoom.getRoomType().trim().isEmpty()) {
                addErrorMessage("Room type is required");
                return null;
            }
            
            if (newRoom.getCapacity() <= 0) {
                addErrorMessage("Capacity must be greater than 0");
                return null;
            }
            
            if (newRoom.getPricePerNight() == null || newRoom.getPricePerNight().compareTo(BigDecimal.ZERO) <= 0) {
                addErrorMessage("Price must be greater than 0");
                return null;
            }
            
            // Set defaults
            newRoom.setActive(true);
            newRoom.setCreatedAt(new Date());
            
            // Try to save to database
            try {
                RoomDAO roomDAO = new RoomDAO();
                Room savedRoom = roomDAO.save(newRoom);
                if (savedRoom != null) {
                    addInfoMessage("Room " + newRoom.getRoomNumber() + " saved to database successfully");
                    LOGGER.info("Room saved to database: " + savedRoom.getRoomNumber());
                } else {
                    addErrorMessage("Failed to save room to database");
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Database save failed, adding to memory only", e);
                addErrorMessage("Database save failed, room added to memory only: " + e.getMessage());
            }
            
            // Add to memory list regardless
            Room memoryRoom = new Room();
            memoryRoom.setId(System.currentTimeMillis()); // Simple ID
            memoryRoom.setRoomNumber(newRoom.getRoomNumber());
            memoryRoom.setRoomType(newRoom.getRoomType());
            memoryRoom.setCapacity(newRoom.getCapacity());
            memoryRoom.setPricePerNight(newRoom.getPricePerNight());
            memoryRoom.setDescription(newRoom.getDescription());
            memoryRoom.setAmenities(newRoom.getAmenities());
            memoryRoom.setActive(true);
            memoryRoom.setCreatedAt(new Date());
            
            rooms.add(memoryRoom);
            
            // Reset form
            newRoom = new Room();
            
            addInfoMessage("Room added successfully! Total rooms: " + rooms.size());
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to add room", e);
            addErrorMessage("Failed to add room: " + e.getMessage());
        }
        
        return null;
    }
    
    public String deleteRoom(Room room) {
        try {
            if (rooms.remove(room)) {
                addInfoMessage("Room " + room.getRoomNumber() + " removed");
            } else {
                addErrorMessage("Room not found");
            }
        } catch (Exception e) {
            addErrorMessage("Failed to delete room: " + e.getMessage());
        }
        return null;
    }
    
    private void addInfoMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", message));
    }
    
    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
    
    // Getters and Setters
    public List<Room> getRooms() {
        if (rooms == null || !dataLoaded) {
            loadRooms();
        }
        return rooms;
    }
    
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }
    
    public Room getNewRoom() {
        if (newRoom == null) {
            newRoom = new Room();
        }
        return newRoom;
    }
    
    public void setNewRoom(Room newRoom) {
        this.newRoom = newRoom;
    }
    
    public int getTotalRooms() {
        return getRooms().size();
    }
    
    public int getAvailableRooms() {
        int count = 0;
        for (Room room : getRooms()) {
            if (room.isActive()) {
                count++;
            }
        }
        return count;
    }
    
    public boolean isDataLoaded() {
        return dataLoaded;
    }
}