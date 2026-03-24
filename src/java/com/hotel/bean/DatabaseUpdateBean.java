package com.hotel.bean;

import com.hotel.entity.Room;
import com.hotel.entity.Guest;
import com.hotel.dao.RoomDAO;
import com.hotel.dao.GuestDAO;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;

/**
 * Database Update Bean for Ethiopian Room Data
 * Provides web interface to update room inventory
 */
@ManagedBean(name = "databaseUpdateBean")
@RequestScoped
public class DatabaseUpdateBean implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(DatabaseUpdateBean.class.getName());
    
    private int roomsAdded = 0;
    private int roomsDeleted = 0;
    private int guestsAdded = 0;
    private boolean updateCompleted = false;
    
    public String executeEthiopianRoomUpdate() {
        try {
            LOGGER.info("Starting Ethiopian room database update...");
            
            // Step 1: Delete old rooms
            deleteOldRooms();
            
            // Step 2: Add new Ethiopian rooms
            addNewEthiopianRooms();
            
            // Step 3: Add new Ethiopian guests
            addNewEthiopianGuests();
            
            updateCompleted = true;
            
            addInfoMessage("Ethiopian room database update completed successfully!");
            addInfoMessage("Added " + roomsAdded + " new rooms, deleted " + roomsDeleted + " old rooms, added " + guestsAdded + " new guests");
            
            LOGGER.info("Ethiopian room update completed - Added: " + roomsAdded + ", Deleted: " + roomsDeleted + ", Guests: " + guestsAdded);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to update Ethiopian room database", e);
            addErrorMessage("Failed to update database: " + e.getMessage());
        }
        
        return null;
    }
    
    private void deleteOldRooms() {
        try {
            RoomDAO roomDAO = new RoomDAO();
            
            // Delete specific old rooms by finding all active rooms and filtering by room number
            String[] oldRoomNumbers = {"104", "105", "204", "403"};
            List<Room> allRooms = roomDAO.findAllActive();
            
            for (String roomNumber : oldRoomNumbers) {
                for (Room room : allRooms) {
                    if (room.getRoomNumber().equals(roomNumber)) {
                        roomDAO.delete(room.getId());
                        roomsDeleted++;
                        LOGGER.info("Deleted old room: " + roomNumber);
                        break; // Only delete the first match
                    }
                }
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error deleting old rooms", e);
        }
    }
    
    private void addNewEthiopianRooms() {
        try {
            RoomDAO roomDAO = new RoomDAO();
            
            // Add new Habesha Standard rooms
            addRoom(roomDAO, "106", "Habesha Standard", 2, "2500.00", 
                    "Newly renovated traditional Ethiopian room with enhanced cultural artifacts and mountain view",
                    "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Cultural Art Display");
            
            addRoom(roomDAO, "107", "Habesha Standard", 2, "2500.00",
                    "Spacious traditional room featuring authentic Ethiopian textiles and garden view",
                    "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Balcony");
            
            addRoom(roomDAO, "108", "Habesha Standard", 3, "2800.00",
                    "Family-friendly traditional room with extra bed and cultural learning materials",
                    "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Extra Bed, Cultural Books");
            
            // Add new Sheba Deluxe rooms
            addRoom(roomDAO, "205", "Sheba Deluxe", 2, "3800.00",
                    "Premium deluxe room with Queen of Sheba themed decor and panoramic city view",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, City View");
            
            addRoom(roomDAO, "206", "Sheba Deluxe", 2, "4000.00",
                    "Luxury deluxe room with private terrace and traditional Ethiopian spa amenities",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Private Terrace, Spa Kit");
            
            addRoom(roomDAO, "207", "Sheba Deluxe", 3, "4200.00",
                    "Spacious deluxe room perfect for small families with Ethiopian cultural experience package",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Cultural Experience Package");
            
            // Add new Lalibela Suite rooms
            addRoom(roomDAO, "304", "Lalibela Suite", 4, "5500.00",
                    "Magnificent suite inspired by Lalibela churches with separate living and dining areas",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Dining Area");
            
            addRoom(roomDAO, "305", "Lalibela Suite", 6, "6200.00",
                    "Grand family suite with two bedrooms and authentic Ethiopian cultural immersion experience",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Two Bedrooms, Cultural Guide");
            
            // Add new Axum Executive rooms
            addRoom(roomDAO, "404", "Axum Executive", 2, "4200.00",
                    "Modern executive room with traditional Ethiopian touches and business center access",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor, Printer Access");
            
            addRoom(roomDAO, "405", "Axum Executive", 2, "4500.00",
                    "Premium executive room with private office space and Ethiopian cultural consultation services",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Private Office, Business Center Access, Traditional Decor, Cultural Consultation");
            
            // Add new Tewahedo Presidential Suite rooms
            addRoom(roomDAO, "501", "Tewahedo Presidential", 8, "8500.00",
                    "Luxurious presidential suite celebrating Ethiopian Orthodox heritage with panoramic views",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Panoramic Balcony, Jacuzzi, Full Kitchen, Butler Service, Cultural Library");
            
            addRoom(roomDAO, "502", "Tewahedo Presidential", 6, "7800.00",
                    "Executive presidential suite with traditional Ethiopian meeting room and cultural artifacts",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Meeting Room, Jacuzzi, Cultural Artifacts, Butler Service");
            
            // Add new Simien Mountain View rooms
            addRoom(roomDAO, "601", "Simien Mountain View", 2, "3200.00",
                    "Eco-friendly room with stunning mountain views and traditional Ethiopian highland decor",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Eco-Friendly Amenities");
            
            addRoom(roomDAO, "602", "Simien Mountain View", 4, "3800.00",
                    "Family mountain view room with traditional Ethiopian highland cultural experience",
                    "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Cultural Experience, Extra Beds");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding new Ethiopian rooms", e);
            throw new RuntimeException("Failed to add new rooms", e);
        }
    }
    
    private void addRoom(RoomDAO roomDAO, String roomNumber, String roomType, int capacity, 
                        String price, String description, String amenities) {
        try {
            Room room = new Room();
            room.setRoomNumber(roomNumber);
            room.setRoomType(roomType);
            room.setCapacity(capacity);
            room.setPricePerNight(new BigDecimal(price));
            room.setDescription(description);
            room.setAmenities(amenities);
            room.setActive(true);
            room.setCreatedAt(new Date());
            
            Room savedRoom = roomDAO.save(room);
            if (savedRoom != null) {
                roomsAdded++;
                LOGGER.info("Added new Ethiopian room: " + roomNumber + " (" + roomType + ")");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to add room " + roomNumber, e);
        }
    }
    
    private void addNewEthiopianGuests() {
        try {
            GuestDAO guestDAO = new GuestDAO();
            
            // Add new Ethiopian guests from different regions
            addGuest(guestDAO, "ፍቅርተ", "ወልደጊዮርጊስ", "fikirte.woldegiorgis@email.com", "+251-912-111222", "ባህር ዳር፣ አማራ ክልል፣ ኢትዮጵያ");
            addGuest(guestDAO, "ሰሎሞን", "ከበደ", "solomon.kebede@email.com", "+251-912-222333", "መቀሌ፣ ትግራይ ክልል፣ ኢትዮጵያ");
            addGuest(guestDAO, "ሩት", "ተክለሃይማኖት", "ruth.teklehaimanot@email.com", "+251-912-333444", "ሐዋሳ፣ ደቡብ ክልል፣ ኢትዮጵያ");
            addGuest(guestDAO, "ዮሴፍ", "ገብረሥላሴ", "yosef.gebresilassie@email.com", "+251-912-444555", "ድሬ ዳዋ፣ ኢትዮጵያ");
            addGuest(guestDAO, "ማርታ", "አስፋው", "marta.asfaw@email.com", "+251-912-555666", "ጅማ፣ ኦሮሚያ ክልል፣ ኢትዮጵያ");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error adding new Ethiopian guests", e);
        }
    }
    
    private void addGuest(GuestDAO guestDAO, String firstName, String lastName, String email, String phone, String address) {
        try {
            Guest guest = new Guest();
            guest.setFirstName(firstName);
            guest.setLastName(lastName);
            guest.setEmail(email);
            guest.setPhone(phone);
            guest.setAddress(address);
            guest.setCreatedAt(new Date());
            
            Guest savedGuest = guestDAO.save(guest);
            if (savedGuest != null) {
                guestsAdded++;
                LOGGER.info("Added new Ethiopian guest: " + firstName + " " + lastName);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to add guest " + firstName + " " + lastName, e);
        }
    }
    
    private void addInfoMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", message));
    }
    
    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
    
    // Getters
    public int getRoomsAdded() { return roomsAdded; }
    public int getRoomsDeleted() { return roomsDeleted; }
    public int getGuestsAdded() { return guestsAdded; }
    public boolean isUpdateCompleted() { return updateCompleted; }
}