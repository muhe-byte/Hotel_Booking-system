package com.hotel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database Updater Utility for Ethiopian Room Data
 * Executes SQL updates directly through JDBC
 */
public class DatabaseUpdater {
    
    private static final Logger LOGGER = Logger.getLogger(DatabaseUpdater.class.getName());
    
    // Database connection parameters - reads from environment variables for cloud deployment
    private static final String DB_URL = buildDbUrl();
    private static final String DB_USER = getEnvOrDefault("MYSQL_ADDON_USER", "root");
    private static final String DB_PASSWORD = getEnvOrDefault("MYSQL_ADDON_PASSWORD", "");

    private static String getEnvOrDefault(String envVar, String defaultValue) {
        String value = System.getenv(envVar);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    private static String buildDbUrl() {
        String host = System.getenv("MYSQL_ADDON_HOST");
        String port = System.getenv("MYSQL_ADDON_PORT");
        String db   = System.getenv("MYSQL_ADDON_DB");
        if (host != null && !host.isEmpty()) {
            return "jdbc:mysql://" + host + ":" + (port != null ? port : "3306") + "/" + db;
        }
        return "jdbc:mysql://localhost:3306/hotel_booking";
    }
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Ethiopian Hotel Room Database Update");
        System.out.println("========================================");
        System.out.println();
        
        DatabaseUpdater updater = new DatabaseUpdater();
        updater.updateEthiopianRooms();
    }
    
    public void updateEthiopianRooms() {
        Connection conn = null;
        Statement stmt = null;
        
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.jdbc.Driver");
            
            // Connect to database
            System.out.println("[INFO] Connecting to MySQL database...");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            stmt = conn.createStatement();
            
            System.out.println("✅ Connected to hotel_booking database");
            System.out.println();
            
            // Step 1: Delete old rooms
            System.out.println("[STEP 1] Deleting old/outdated rooms...");
            deleteOldRooms(stmt);
            
            // Step 2: Add new Ethiopian rooms
            System.out.println("[STEP 2] Adding new Ethiopian rooms...");
            addNewRooms(stmt);
            
            // Step 3: Update existing room prices
            System.out.println("[STEP 3] Updating room prices...");
            updateRoomPrices(stmt);
            
            // Step 4: Add new Ethiopian guests
            System.out.println("[STEP 4] Adding new Ethiopian guests...");
            addNewGuests(stmt);
            
            // Step 5: Verify results
            System.out.println("[STEP 5] Verifying results...");
            verifyResults(stmt);
            
            System.out.println();
            System.out.println("✅ Ethiopian room database update completed successfully!");
            
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC driver not found: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "JDBC driver not found", e);
        } catch (SQLException e) {
            System.err.println("❌ Database error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Database error during update", e);
        } finally {
            // Close connections
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing database connections", e);
            }
        }
    }
    
    private void deleteOldRooms(Statement stmt) throws SQLException {
        // Delete specific old rooms
        String deleteOldRooms = "DELETE FROM rooms WHERE room_number IN ('104', '105', '204', '403')";
        int deletedCount = stmt.executeUpdate(deleteOldRooms);
        System.out.println("   Deleted " + deletedCount + " old rooms");
        
        // Delete inactive rooms
        String deleteInactive = "DELETE FROM rooms WHERE is_active = FALSE";
        int inactiveCount = stmt.executeUpdate(deleteInactive);
        System.out.println("   Deleted " + inactiveCount + " inactive rooms");
    }
    
    private void addNewRooms(Statement stmt) throws SQLException {
        // Add new Habesha Standard rooms
        addRoom(stmt, "106", "Habesha Standard", 2, 2500.00, 
                "Newly renovated traditional Ethiopian room with enhanced cultural artifacts and mountain view",
                "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Cultural Art Display");
        
        addRoom(stmt, "107", "Habesha Standard", 2, 2500.00,
                "Spacious traditional room featuring authentic Ethiopian textiles and garden view",
                "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Balcony");
        
        addRoom(stmt, "108", "Habesha Standard", 3, 2800.00,
                "Family-friendly traditional room with extra bed and cultural learning materials",
                "Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Extra Bed, Cultural Books");
        
        // Add new Sheba Deluxe rooms
        addRoom(stmt, "205", "Sheba Deluxe", 2, 3800.00,
                "Premium deluxe room with Queen of Sheba themed decor and panoramic city view",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, City View");
        
        addRoom(stmt, "206", "Sheba Deluxe", 2, 4000.00,
                "Luxury deluxe room with private terrace and traditional Ethiopian spa amenities",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Private Terrace, Spa Kit");
        
        addRoom(stmt, "207", "Sheba Deluxe", 3, 4200.00,
                "Spacious deluxe room perfect for small families with Ethiopian cultural experience package",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Cultural Experience Package");
        
        // Add new Lalibela Suite rooms
        addRoom(stmt, "304", "Lalibela Suite", 4, 5500.00,
                "Magnificent suite inspired by Lalibela churches with separate living and dining areas",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Dining Area");
        
        addRoom(stmt, "305", "Lalibela Suite", 6, 6200.00,
                "Grand family suite with two bedrooms and authentic Ethiopian cultural immersion experience",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Two Bedrooms, Cultural Guide");
        
        // Add new Axum Executive rooms
        addRoom(stmt, "404", "Axum Executive", 2, 4200.00,
                "Modern executive room with traditional Ethiopian touches and business center access",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor, Printer Access");
        
        addRoom(stmt, "405", "Axum Executive", 2, 4500.00,
                "Premium executive room with private office space and Ethiopian cultural consultation services",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Private Office, Business Center Access, Traditional Decor, Cultural Consultation");
        
        // Add new Tewahedo Presidential Suite rooms
        addRoom(stmt, "501", "Tewahedo Presidential", 8, 8500.00,
                "Luxurious presidential suite celebrating Ethiopian Orthodox heritage with panoramic views",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Panoramic Balcony, Jacuzzi, Full Kitchen, Butler Service, Cultural Library");
        
        addRoom(stmt, "502", "Tewahedo Presidential", 6, 7800.00,
                "Executive presidential suite with traditional Ethiopian meeting room and cultural artifacts",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Meeting Room, Jacuzzi, Cultural Artifacts, Butler Service");
        
        // Add new Simien Mountain View rooms
        addRoom(stmt, "601", "Simien Mountain View", 2, 3200.00,
                "Eco-friendly room with stunning mountain views and traditional Ethiopian highland decor",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Eco-Friendly Amenities");
        
        addRoom(stmt, "602", "Simien Mountain View", 4, 3800.00,
                "Family mountain view room with traditional Ethiopian highland cultural experience",
                "Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Cultural Experience, Extra Beds");
        
        System.out.println("   Added 14 new Ethiopian rooms");
    }
    
    private void addRoom(Statement stmt, String roomNumber, String roomType, int capacity, 
                        double price, String description, String amenities) throws SQLException {
        String sql = String.format(
            "INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) " +
            "VALUES ('%s', '%s', %d, %.2f, '%s', '%s', TRUE)",
            roomNumber, roomType, capacity, price, 
            description.replace("'", "\\'"), amenities.replace("'", "\\'")
        );
        stmt.executeUpdate(sql);
    }
    
    private void updateRoomPrices(Statement stmt) throws SQLException {
        // 5% price increase for existing rooms
        String[] roomTypes = {"Habesha Standard", "Sheba Deluxe", "Lalibela Suite", "Axum Executive"};
        
        for (String roomType : roomTypes) {
            String sql = String.format(
                "UPDATE rooms SET price_per_night = ROUND(price_per_night * 1.05, 2) WHERE room_type = '%s'",
                roomType
            );
            int updated = stmt.executeUpdate(sql);
            System.out.println("   Updated " + updated + " " + roomType + " room prices (+5%)");
        }
    }
    
    private void addNewGuests(Statement stmt) throws SQLException {
        // Add new Ethiopian guests
        addGuest(stmt, "ፍቅርተ", "ወልደጊዮርጊስ", "fikirte.woldegiorgis@email.com", "+251-912-111222", "ባህር ዳር፣ አማራ ክልል፣ ኢትዮጵያ");
        addGuest(stmt, "ሰሎሞን", "ከበደ", "solomon.kebede@email.com", "+251-912-222333", "መቀሌ፣ ትግራይ ክልል፣ ኢትዮጵያ");
        addGuest(stmt, "ሩት", "ተክለሃይማኖት", "ruth.teklehaimanot@email.com", "+251-912-333444", "ሐዋሳ፣ ደቡብ ክልል፣ ኢትዮጵያ");
        addGuest(stmt, "ዮሴፍ", "ገብረሥላሴ", "yosef.gebresilassie@email.com", "+251-912-444555", "ድሬ ዳዋ፣ ኢትዮጵያ");
        addGuest(stmt, "ማርታ", "አስፋው", "marta.asfaw@email.com", "+251-912-555666", "ጅማ፣ ኦሮሚያ ክልል፣ ኢትዮጵያ");
        
        System.out.println("   Added 5 new Ethiopian guests");
    }
    
    private void addGuest(Statement stmt, String firstName, String lastName, String email, String phone, String address) throws SQLException {
        String sql = String.format(
            "INSERT INTO guests (first_name, last_name, email, phone, address) VALUES ('%s', '%s', '%s', '%s', '%s')",
            firstName, lastName, email, phone, address
        );
        stmt.executeUpdate(sql);
    }
    
    private void verifyResults(Statement stmt) throws SQLException {
        // Count total rooms
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM rooms WHERE is_active = TRUE");
        if (rs.next()) {
            System.out.println("   Total active rooms: " + rs.getInt("count"));
        }
        
        // Count room types
        rs = stmt.executeQuery("SELECT COUNT(DISTINCT room_type) as count FROM rooms WHERE is_active = TRUE");
        if (rs.next()) {
            System.out.println("   Room types available: " + rs.getInt("count"));
        }
        
        // Show room type summary
        System.out.println();
        System.out.println("Room Type Summary:");
        System.out.println("==================");
        rs = stmt.executeQuery(
            "SELECT room_type, COUNT(*) as count, " +
            "CONCAT(FORMAT(MIN(price_per_night), 2), ' - ', FORMAT(MAX(price_per_night), 2), ' ETB') as price_range " +
            "FROM rooms WHERE is_active = TRUE GROUP BY room_type ORDER BY MIN(price_per_night)"
        );
        
        while (rs.next()) {
            System.out.printf("%-25s %2d rooms  %s%n", 
                rs.getString("room_type"), 
                rs.getInt("count"), 
                rs.getString("price_range")
            );
        }
        
        rs.close();
    }
}