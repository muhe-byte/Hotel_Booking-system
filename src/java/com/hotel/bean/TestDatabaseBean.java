package com.hotel.bean;

import com.hotel.config.DatabaseConfig;
import com.hotel.util.DatabaseUtil;
import com.hotel.dao.RoomDAO;
import com.hotel.entity.Room;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 * Test bean for database connectivity and room operations
 */
@ManagedBean(name = "testDatabaseBean")
@ViewScoped
public class TestDatabaseBean implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(TestDatabaseBean.class.getName());
    
    private boolean connectionTested = false;
    private boolean connectionSuccessful = false;
    private String databaseUrl = "";
    private int roomCount = 0;
    private int guestCount = 0;
    private int bookingCount = 0;
    
    public String testConnection() {
        try {
            LOGGER.info("Testing database connection...");
            
            // Test basic connection
            Connection conn = DatabaseConfig.getConnection();
            if (conn != null && !conn.isClosed()) {
                connectionSuccessful = true;
                databaseUrl = conn.getMetaData().getURL();
                
                // Get table counts
                try {
                    roomCount = DatabaseUtil.getTableCount("rooms");
                    guestCount = DatabaseUtil.getTableCount("guests");
                    bookingCount = DatabaseUtil.getTableCount("bookings");
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Could not get table counts", e);
                }
                
                DatabaseConfig.returnConnection(conn);
                
                addInfoMessage("Database connection successful! Rooms: " + roomCount + ", Guests: " + guestCount + ", Bookings: " + bookingCount);
                LOGGER.info("Database connection test successful");
            } else {
                connectionSuccessful = false;
                addErrorMessage("Database connection failed - connection is null or closed");
            }
            
        } catch (SQLException e) {
            connectionSuccessful = false;
            addErrorMessage("Database connection failed: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Database connection test failed", e);
        } catch (Exception e) {
            connectionSuccessful = false;
            addErrorMessage("Unexpected error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Unexpected error during connection test", e);
        }
        
        connectionTested = true;
        return null;
    }
    
    public String testRoomLoading() {
        try {
            LOGGER.info("Testing room loading from database...");
            
            RoomDAO roomDAO = new RoomDAO();
            List<Room> rooms = roomDAO.findAllActive();
            
            if (rooms != null) {
                addInfoMessage("Room loading successful! Found " + rooms.size() + " active rooms");
                LOGGER.info("Loaded " + rooms.size() + " rooms from database");
                
                // Log first few rooms for debugging
                for (int i = 0; i < Math.min(3, rooms.size()); i++) {
                    Room room = rooms.get(i);
                    LOGGER.info("Room " + (i+1) + ": " + room.getRoomNumber() + " - " + room.getRoomType() + " - ETB " + room.getPricePerNight());
                }
            } else {
                addErrorMessage("Room loading failed - returned null");
            }
            
        } catch (Exception e) {
            addErrorMessage("Room loading failed: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Room loading test failed", e);
        }
        
        return null;
    }
    
    public String createSampleRoom() {
        try {
            LOGGER.info("Creating sample Ethiopian room...");
            
            // Create a test room
            Room testRoom = new Room();
            testRoom.setRoomNumber("TEST" + System.currentTimeMillis() % 1000);
            testRoom.setRoomType("Habesha Standard");
            testRoom.setCapacity(2);
            testRoom.setPricePerNight(new BigDecimal("2500.00"));
            testRoom.setDescription("Test Ethiopian room created by TestDatabaseBean");
            testRoom.setAmenities("Free WiFi, Air Conditioning, Ethiopian Coffee Service");
            testRoom.setActive(true);
            testRoom.setCreatedAt(new Date());
            
            // Save to database
            RoomDAO roomDAO = new RoomDAO();
            Room savedRoom = roomDAO.save(testRoom);
            
            if (savedRoom != null && savedRoom.getId() != null) {
                addInfoMessage("Sample room created successfully! Room " + savedRoom.getRoomNumber() + " (ID: " + savedRoom.getId() + ")");
                LOGGER.info("Created test room: " + savedRoom.getRoomNumber() + " with ID: " + savedRoom.getId());
            } else {
                addErrorMessage("Failed to create sample room - save returned null or no ID");
            }
            
        } catch (Exception e) {
            addErrorMessage("Failed to create sample room: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Sample room creation failed", e);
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
    public boolean isConnectionTested() {
        return connectionTested;
    }
    
    public boolean isConnectionSuccessful() {
        return connectionSuccessful;
    }
    
    public String getDatabaseUrl() {
        return databaseUrl;
    }
    
    public int getRoomCount() {
        return roomCount;
    }
    
    public int getGuestCount() {
        return guestCount;
    }
    
    public int getBookingCount() {
        return bookingCount;
    }
}