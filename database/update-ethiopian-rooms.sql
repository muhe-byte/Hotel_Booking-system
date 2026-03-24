-- Update Ethiopian Room Data - Add New Rooms and Delete Old Ones
-- Execute this script to refresh the hotel room inventory
-- Database: hotel_booking

USE hotel_booking;

-- ========================================
-- STEP 1: DELETE OLD/OUTDATED ROOMS
-- ========================================

-- Delete specific old rooms (example: removing rooms that need renovation)
DELETE FROM rooms WHERE room_number IN ('104', '105', '204', '403');

-- Delete any inactive rooms
DELETE FROM rooms WHERE is_active = FALSE;

-- Show remaining rooms after deletion
SELECT 'Rooms after deletion:' as info, COUNT(*) as count FROM rooms;

-- ========================================
-- STEP 2: ADD NEW ETHIOPIAN ROOMS
-- ========================================

-- Add new Habesha Standard rooms (Floor 1)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
('106', 'Habesha Standard', 2, 2500.00, 'Newly renovated traditional Ethiopian room with enhanced cultural artifacts and mountain view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Cultural Art Display', TRUE),
('107', 'Habesha Standard', 2, 2500.00, 'Spacious traditional room featuring authentic Ethiopian textiles and garden view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Balcony', TRUE),
('108', 'Habesha Standard', 3, 2800.00, 'Family-friendly traditional room with extra bed and cultural learning materials', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, Smart TV, Extra Bed, Cultural Books', TRUE);

-- Add new Sheba Deluxe rooms (Floor 2)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
('205', 'Sheba Deluxe', 2, 3800.00, 'Premium deluxe room with Queen of Sheba themed decor and panoramic city view', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, City View', TRUE),
('206', 'Sheba Deluxe', 2, 4000.00, 'Luxury deluxe room with private terrace and traditional Ethiopian spa amenities', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Private Terrace, Spa Kit', TRUE),
('207', 'Sheba Deluxe', 3, 4200.00, 'Spacious deluxe room perfect for small families with Ethiopian cultural experience package', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar, Cultural Experience Package', TRUE);

-- Add new Lalibela Suite rooms (Floor 3)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
('304', 'Lalibela Suite', 4, 5500.00, 'Magnificent suite inspired by Lalibela churches with separate living and dining areas', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Dining Area', TRUE),
('305', 'Lalibela Suite', 6, 6200.00, 'Grand family suite with two bedrooms and authentic Ethiopian cultural immersion experience', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi, Two Bedrooms, Cultural Guide', TRUE);

-- Add new Axum Executive rooms (Floor 4)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
('404', 'Axum Executive', 2, 4200.00, 'Modern executive room with traditional Ethiopian touches and business center access', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor, Printer Access', TRUE),
('405', 'Axum Executive', 2, 4500.00, 'Premium executive room with private office space and Ethiopian cultural consultation services', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Private Office, Business Center Access, Traditional Decor, Cultural Consultation', TRUE);

-- Add new premium room types
-- King's Presidential Suite (New premium category)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
('501', 'King''s Presidential', 8, 8500.00, 'Luxurious presidential suite celebrating Ethiopian royal heritage with panoramic views', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Panoramic Balcony, Jacuzzi, Full Kitchen, Butler Service, Cultural Library', TRUE),
('502', 'King''s Presidential', 6, 7800.00, 'Executive presidential suite with traditional Ethiopian meeting room and cultural artifacts', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Meeting Room, Jacuzzi, Cultural Artifacts, Butler Service', TRUE);

-- Simien Mountain View rooms (New category with nature theme)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
('601', 'Simien Mountain View', 2, 3200.00, 'Eco-friendly room with stunning mountain views and traditional Ethiopian highland decor', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Eco-Friendly Amenities', TRUE),
('602', 'Simien Mountain View', 4, 3800.00, 'Family mountain view room with traditional Ethiopian highland cultural experience', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Traditional Highland Furniture, Mountain View, Cultural Experience, Extra Beds', TRUE);

-- ========================================
-- STEP 3: UPDATE EXISTING ROOM PRICES (Ethiopian Birr adjustment)
-- ========================================

-- Increase prices slightly for inflation adjustment (5% increase)
UPDATE rooms SET price_per_night = ROUND(price_per_night * 1.05, 2) WHERE room_type = 'Habesha Standard';
UPDATE rooms SET price_per_night = ROUND(price_per_night * 1.05, 2) WHERE room_type = 'Sheba Deluxe';
UPDATE rooms SET price_per_night = ROUND(price_per_night * 1.05, 2) WHERE room_type = 'Lalibela Suite';
UPDATE rooms SET price_per_night = ROUND(price_per_night * 1.05, 2) WHERE room_type = 'Axum Executive';

-- ========================================
-- STEP 4: ADD NEW ETHIOPIAN GUESTS
-- ========================================

-- Add more diverse Ethiopian guest data
INSERT INTO guests (first_name, last_name, email, phone, address) VALUES
-- Additional Ethiopian names representing different regions
('ፍቅርተ', 'ወልደጊዮርጊስ', 'fikirte.woldegiorgis@email.com', '+251-912-111222', 'ባህር ዳር፣ አማራ ክልል፣ ኢትዮጵያ'),
('ሰሎሞን', 'ከበደ', 'solomon.kebede@email.com', '+251-912-222333', 'መቀሌ፣ ትግራይ ክልል፣ ኢትዮጵያ'),
('ሩት', 'ተክለሃይማኖት', 'ruth.teklehaimanot@email.com', '+251-912-333444', 'ሐዋሳ፣ ደቡብ ክልል፣ ኢትዮጵያ'),
('ዮሴፍ', 'ገብረሥላሴ', 'yosef.gebresilassie@email.com', '+251-912-444555', 'ድሬ ዳዋ፣ ኢትዮጵያ'),
('ማርታ', 'አስፋው', 'marta.asfaw@email.com', '+251-912-555666', 'ጅማ፣ ኦሮሚያ ክልል፣ ኢትዮጵያ'),
('ገብረመድህን', 'ተሾመ', 'gebremedhin.teshome@email.com', '+251-912-666777', 'ጎንደር፣ አማራ ክልል፣ ኢትዮጵያ'),
('ሰናይት', 'ሃይሉ', 'senait.hailu@email.com', '+251-912-777888', 'አዲግራት፣ ትግራይ ክልል፣ ኢትዮጵያ'),
('አብርሃም', 'ወልደማርያም', 'abraham.woldemariam@email.com', '+251-912-888999', 'አርባ ምንጭ፣ ደቡብ ክልል፣ ኢትዮጵያ'),
('ሄኖክ', 'ገብረእግዚአብሔር', 'henok.gebreegziabher@email.com', '+251-912-999000', 'ደሴ፣ ኦሮሚያ ክልል፣ ኢትዮጵያ'),
('ሳባ', 'ተፈሪ', 'saba.teferi@email.com', '+251-912-000111', 'አሰላ፣ አፋር ክልል፣ ኢትዮጵያ');

-- ========================================
-- STEP 5: VERIFICATION AND SUMMARY
-- ========================================

-- Show updated room inventory
SELECT 'UPDATED ROOM INVENTORY' as info;
SELECT '========================' as separator;

SELECT room_type as 'Room Type', 
       COUNT(*) as 'Total Rooms',
       CONCAT(FORMAT(MIN(price_per_night), 2), ' ETB') as 'Min Price',
       CONCAT(FORMAT(MAX(price_per_night), 2), ' ETB') as 'Max Price',
       CONCAT(FORMAT(AVG(price_per_night), 2), ' ETB') as 'Avg Price'
FROM rooms 
WHERE is_active = TRUE
GROUP BY room_type
ORDER BY MIN(price_per_night);

-- Show total counts
SELECT 'SUMMARY STATISTICS' as info;
SELECT '==================' as separator;
SELECT 'Total Active Rooms' as metric, COUNT(*) as count FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Guests' as metric, COUNT(*) as count FROM guests
UNION ALL
SELECT 'Total Bookings' as metric, COUNT(*) as count FROM bookings;

-- Show new rooms added
SELECT 'NEW ROOMS ADDED' as info;
SELECT '===============' as separator;
SELECT room_number, room_type, capacity, 
       CONCAT(FORMAT(price_per_night, 2), ' ETB') as price,
       LEFT(description, 50) as description_preview
FROM rooms 
WHERE room_number IN ('106', '107', '108', '205', '206', '207', '304', '305', '404', '405', '501', '502', '601', '602')
ORDER BY room_number;

-- Show room availability for next 30 days
SELECT 'ROOM AVAILABILITY STATUS' as info;
SELECT '========================' as separator;
SELECT r.room_type,
       COUNT(r.id) as total_rooms,
       COUNT(r.id) - COALESCE(booked.booked_count, 0) as available_rooms,
       COALESCE(booked.booked_count, 0) as currently_booked
FROM rooms r
LEFT JOIN (
    SELECT room_id, COUNT(*) as booked_count
    FROM bookings 
    WHERE booking_status = 'CONFIRMED' 
    AND check_in_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
    AND check_out_date >= CURDATE()
    GROUP BY room_id
) booked ON r.id = booked.room_id
WHERE r.is_active = TRUE
GROUP BY r.room_type
ORDER BY r.room_type;

SELECT 'Ethiopian Room Data Update Complete!' as status;
SELECT 'Database now contains fresh Ethiopian hotel inventory.' as message;