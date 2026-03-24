-- Direct WAMP MySQL Update for Ethiopian Rooms
-- Execute this in phpMyAdmin or MySQL command line
-- Database: hotel_booking

USE hotel_booking;

-- Show current room count
SELECT 'BEFORE UPDATE - Current Rooms:' as info, COUNT(*) as count FROM rooms WHERE is_active = TRUE;

-- ========================================
-- STEP 1: DELETE OLD ROOMS
-- ========================================

-- Delete specific old rooms that need to be replaced
DELETE FROM rooms WHERE room_number IN ('104', '105', '204', '403');

-- Delete any inactive rooms
DELETE FROM rooms WHERE is_active = FALSE;

SELECT 'Rooms after deletion:' as info, COUNT(*) as count FROM rooms WHERE is_active = TRUE;

-- ========================================
-- STEP 2: ADD NEW ETHIOPIAN ROOMS
-- ========================================

-- New Habesha Standard rooms (Enhanced traditional)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) VALUES
('106', 'Habesha Standard', 2, 2500.00, 'Newly renovated traditional Ethiopian room with enhanced cultural artifacts and mountain view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Cultural Art Display', TRUE, NOW()),
('107', 'Habesha Standard', 2, 2500.00, 'Spacious traditional room featuring authentic Ethiopian textiles and garden view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Balcony', TRUE, NOW()),
('108', 'Habesha Standard', 3, 2800.00, 'Family-friendly traditional room with extra bed and cultural learning materials', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Extra Bed, Cultural Books', TRUE, NOW());

-- New Sheba Deluxe rooms (Queen of Sheba inspired)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) VALUES
('205', 'Sheba Deluxe', 2, 3800.00, 'Premium deluxe room with Queen of Sheba themed decor and panoramic city view', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, City View', TRUE, NOW()),
('206', 'Sheba Deluxe', 2, 4000.00, 'Luxury deluxe room with private terrace and traditional Ethiopian spa amenities', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Private Terrace, Spa Kit', TRUE, NOW()),
('207', 'Sheba Deluxe', 3, 4200.00, 'Spacious deluxe room perfect for small families with Ethiopian cultural experience package', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Cultural Experience Package', TRUE, NOW());

-- New Lalibela Suite rooms (Rock church luxury)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) VALUES
('304', 'Lalibela Suite', 4, 5500.00, 'Magnificent suite inspired by Lalibela churches with separate living and dining areas', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Dining Area', TRUE, NOW()),
('305', 'Lalibela Suite', 6, 6200.00, 'Grand family suite with two bedrooms and authentic Ethiopian cultural immersion experience', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Two Bedrooms, Cultural Guide', TRUE, NOW());

-- New Axum Executive rooms (Business with culture)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) VALUES
('404', 'Axum Executive', 2, 4200.00, 'Modern executive room with traditional Ethiopian touches and business center access', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor, Printer Access', TRUE, NOW()),
('405', 'Axum Executive', 2, 4500.00, 'Premium executive room with private office space and Ethiopian cultural consultation services', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Private Office, Business Center Access, Traditional Decor, Cultural Consultation', TRUE, NOW());

-- NEW CATEGORY: King's Presidential Suite (Premium luxury)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) VALUES
('501', 'King''s Presidential', 8, 8500.00, 'Luxurious presidential suite celebrating Ethiopian royal heritage with panoramic views', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Panoramic Balcony, Jacuzzi, Full Kitchen, Butler Service, Cultural Library', TRUE, NOW()),
('502', 'King''s Presidential', 6, 7800.00, 'Executive presidential suite with traditional Ethiopian meeting room and cultural artifacts', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Meeting Room, Jacuzzi, Cultural Artifacts, Butler Service', TRUE, NOW());

-- NEW CATEGORY: Simien Mountain View (Nature themed)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active, created_at) VALUES
('601', 'Simien Mountain View', 2, 3200.00, 'Eco-friendly room with stunning mountain views and traditional Ethiopian highland decor', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Eco-Friendly Amenities', TRUE, NOW()),
('602', 'Simien Mountain View', 4, 3800.00, 'Family mountain view room with traditional Ethiopian highland cultural experience', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Cultural Experience, Extra Beds', TRUE, NOW());

-- ========================================
-- STEP 3: UPDATE EXISTING ROOM PRICES
-- ========================================

-- Apply 5% price increase for inflation adjustment
UPDATE rooms SET price_per_night = ROUND(price_per_night * 1.05, 2) 
WHERE room_type IN ('Habesha Standard', 'Sheba Deluxe', 'Lalibela Suite', 'Axum Executive') 
AND room_number NOT IN ('106', '107', '108', '205', '206', '207', '304', '305', '404', '405');

-- ========================================
-- STEP 4: ADD NEW ETHIOPIAN GUESTS
-- ========================================

-- Add diverse Ethiopian guests from different regions
INSERT INTO guests (first_name, last_name, email, phone, address, created_at) VALUES
('ፍቅርተ', 'ወልደጊዮርጊስ', 'fikirte.woldegiorgis@email.com', '+251-912-111222', 'ባህር ዳር፣ አማራ ክልል፣ ኢትዮጵያ', NOW()),
('ሰሎሞን', 'ከበደ', 'solomon.kebede@email.com', '+251-912-222333', 'መቀሌ፣ ትግራይ ክልል፣ ኢትዮጵያ', NOW()),
('ሩት', 'ተክለሃይማኖት', 'ruth.teklehaimanot@email.com', '+251-912-333444', 'ሐዋሳ፣ ደቡብ ክልል፣ ኢትዮጵያ', NOW()),
('ዮሴፍ', 'ገብረሥላሴ', 'yosef.gebresilassie@email.com', '+251-912-444555', 'ድሬ ዳዋ፣ ኢትዮጵያ', NOW()),
('ማርታ', 'አስፋው', 'marta.asfaw@email.com', '+251-912-555666', 'ጅማ፣ ኦሮሚያ ክልል፣ ኢትዮጵያ', NOW());

-- ========================================
-- VERIFICATION AND RESULTS
-- ========================================

-- Show updated room inventory
SELECT 'UPDATED ROOM INVENTORY' as section;

SELECT 
    room_type as 'Ethiopian Room Type',
    COUNT(*) as 'Total Rooms',
    MIN(capacity) as 'Min Capacity',
    MAX(capacity) as 'Max Capacity',
    CONCAT(FORMAT(MIN(price_per_night), 2), ' ETB') as 'Min Price',
    CONCAT(FORMAT(MAX(price_per_night), 2), ' ETB') as 'Max Price',
    CONCAT(FORMAT(AVG(price_per_night), 2), ' ETB') as 'Avg Price'
FROM rooms 
WHERE is_active = TRUE
GROUP BY room_type
ORDER BY AVG(price_per_night);

-- Show all new rooms added
SELECT 'NEW ROOMS ADDED' as section;

SELECT 
    room_number as 'Room #',
    room_type as 'Ethiopian Type',
    capacity as 'Capacity',
    CONCAT(FORMAT(price_per_night, 2), ' ETB') as 'Price/Night',
    LEFT(description, 60) as 'Description Preview'
FROM rooms 
WHERE room_number IN ('106', '107', '108', '205', '206', '207', '304', '305', '404', '405', '501', '502', '601', '602')
ORDER BY room_number;

-- Summary statistics
SELECT 'SUMMARY STATISTICS' as section;

SELECT 'Total Active Rooms' as metric, COUNT(*) as value FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Room Types' as metric, COUNT(DISTINCT room_type) as value FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Guest Capacity' as metric, SUM(capacity) as value FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Average Price (ETB)' as metric, ROUND(AVG(price_per_night), 2) as value FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Ethiopian Guests' as metric, COUNT(*) as value FROM guests
UNION ALL
SELECT 'Total Bookings' as metric, COUNT(*) as value FROM bookings;

-- Show price ranges
SELECT 'PRICE CATEGORIES' as section;

SELECT 
    CASE 
        WHEN price_per_night < 3000 THEN 'Budget (Under 3000 ETB)'
        WHEN price_per_night BETWEEN 3000 AND 5000 THEN 'Mid-Range (3000-5000 ETB)'
        WHEN price_per_night BETWEEN 5000 AND 7000 THEN 'Luxury (5000-7000 ETB)'
        ELSE 'Premium (Over 7000 ETB)'
    END as 'Price Category',
    COUNT(*) as 'Room Count',
    GROUP_CONCAT(DISTINCT room_type) as 'Room Types'
FROM rooms 
WHERE is_active = TRUE
GROUP BY 
    CASE 
        WHEN price_per_night < 3000 THEN 1
        WHEN price_per_night BETWEEN 3000 AND 5000 THEN 2
        WHEN price_per_night BETWEEN 5000 AND 7000 THEN 3
        ELSE 4
    END
ORDER BY 
    CASE 
        WHEN price_per_night < 3000 THEN 1
        WHEN price_per_night BETWEEN 3000 AND 5000 THEN 2
        WHEN price_per_night BETWEEN 5000 AND 7000 THEN 3
        ELSE 4
    END;

SELECT 'Ethiopian Room Database Update Complete!' as status;
SELECT 'Your hotel now has fresh Ethiopian room inventory!' as message;