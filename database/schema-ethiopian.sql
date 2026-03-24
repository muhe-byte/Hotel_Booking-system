-- Hotel Room Booking System Database Schema - Ethiopian Standard
-- Compatible with MySQL 5.7+ and MySQL Connector Java 5.1.49
-- Execute this script in your MySQL database: hotel_booking

-- Create database (run this if database doesn't exist)
-- CREATE DATABASE IF NOT EXISTS hotel_booking;
-- USE hotel_booking;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS guests;
DROP TABLE IF EXISTS rooms;

-- Rooms table - stores hotel room information
CREATE TABLE rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(10) UNIQUE NOT NULL,
    room_type VARCHAR(50) NOT NULL,
    capacity INT NOT NULL,
    price_per_night DECIMAL(10,2) NOT NULL,
    description TEXT,
    amenities TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Guests table - stores guest information
CREATE TABLE guests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bookings table - core table for availability checking and reservations
CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_reference VARCHAR(20) UNIQUE NOT NULL,
    room_id BIGINT NOT NULL,
    guest_id BIGINT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    number_of_nights INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    booking_status ENUM('CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'CONFIRMED',
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (guest_id) REFERENCES guests(id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Indexes for optimal performance (especially for availability queries)
CREATE INDEX idx_room_dates ON bookings(room_id, check_in_date, check_out_date);
CREATE INDEX idx_booking_reference ON bookings(booking_reference);
CREATE INDEX idx_booking_status ON bookings(booking_status);
CREATE INDEX idx_room_type ON rooms(room_type);
CREATE INDEX idx_guest_email ON guests(email);
CREATE INDEX idx_check_dates ON bookings(check_in_date, check_out_date);

-- Insert Ethiopian-style room data (prices in Ethiopian Birr - ETB)
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
-- Habesha Standard Rooms (Traditional Ethiopian style)
('አ101', 'Habesha Standard', 2, 2500.00, 'Traditional Ethiopian-style room with cultural decor and city view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV', TRUE),
('አ102', 'Habesha Standard', 2, 2500.00, 'Traditional Ethiopian-style room with cultural decor and city view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV', TRUE),
('አ103', 'Habesha Standard', 2, 2500.00, 'Traditional Ethiopian-style room with cultural decor and city view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV', TRUE),
('አ104', 'Habesha Standard', 2, 2500.00, 'Traditional Ethiopian-style room with cultural decor and city view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV', TRUE),
('አ105', 'Habesha Standard', 2, 2500.00, 'Traditional Ethiopian-style room with cultural decor and city view', 'Free WiFi, Air Conditioning, Ethiopian Coffee Service, Traditional Furniture, TV', TRUE),

-- Sheba Deluxe Rooms (Named after Queen of Sheba)
('ሸ201', 'Sheba Deluxe', 2, 3800.00, 'Elegant room inspired by Queen of Sheba with premium Ethiopian amenities', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar', TRUE),
('ሸ202', 'Sheba Deluxe', 2, 3800.00, 'Elegant room inspired by Queen of Sheba with premium Ethiopian amenities', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar', TRUE),
('ሸ203', 'Sheba Deluxe', 2, 3800.00, 'Elegant room inspired by Queen of Sheba with premium Ethiopian amenities', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar', TRUE),
('ሸ204', 'Sheba Deluxe', 2, 3800.00, 'Elegant room inspired by Queen of Sheba with premium Ethiopian amenities', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee & Tea Station, Traditional Art, Mini Bar', TRUE),

-- Lalibela Suite Rooms (Named after historic city)
('ላ301', 'Lalibela Suite', 4, 5500.00, 'Luxury suite with separate living area inspired by Lalibela rock churches', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi', TRUE),
('ላ302', 'Lalibela Suite', 4, 5500.00, 'Luxury suite with separate living area inspired by Lalibela rock churches', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi', TRUE),
('ላ303', 'Lalibela Suite', 4, 5500.00, 'Luxury suite with separate living area inspired by Lalibela rock churches', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Ceremony Setup, Traditional Furniture, Balcony, Jacuzzi', TRUE),

-- Axum Executive Rooms (Named after ancient kingdom)
('አክ401', 'Axum Executive', 2, 4200.00, 'Executive room with business amenities and Ethiopian cultural elements', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor', TRUE),
('አክ402', 'Axum Executive', 2, 4200.00, 'Executive room with business amenities and Ethiopian cultural elements', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor', TRUE),
('አክ403', 'Axum Executive', 2, 4200.00, 'Executive room with business amenities and Ethiopian cultural elements', 'Free WiFi, Air Conditioning, Smart TV, Ethiopian Coffee Service, Work Desk, Business Center Access, Traditional Decor', TRUE);

-- Insert Ethiopian guest data for testing
INSERT INTO guests (first_name, last_name, email, phone, address) VALUES
-- Ethiopian names with proper cultural representation
('አበበ', 'ተስፋዬ', 'abebe.tesfaye@email.com', '+251-911-123456', 'ቦሌ ክፍለ ከተማ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ሀና', 'መንግስቱ', 'hana.mengistu@email.com', '+251-911-234567', 'ፒያሳ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ዳንኤል', 'አለሙ', 'daniel.alemu@email.com', '+251-911-345678', 'መርካቶ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ሳራ', 'ገብረማርያም', 'sara.gebremariam@email.com', '+251-911-456789', 'ካዛንቺስ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ሙሉጌታ', 'ወልደሚካኤል', 'mulugeta.woldemichael@email.com', '+251-911-567890', 'ጎፋ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ሄለን', 'ታደሰ', 'helen.tadesse@email.com', '+251-911-678901', 'ሰሚት አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ተክለ', 'ሃይሌ', 'tekle.haile@email.com', '+251-911-789012', 'ኮልፌ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ብርሃን', 'ዮሃንስ', 'birhan.yohannes@email.com', '+251-911-890123', 'ኪርኮስ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ሰላም', 'ደሳለኝ', 'selam.desalegn@email.com', '+251-911-901234', 'ሌቡ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ'),
('ገነት', 'ፍቅሩ', 'genet.fikru@email.com', '+251-911-012345', 'ጉልሌ አካባቢ፣ አዲስ አበባ፣ ኢትዮጵያ');

-- Insert sample booking data for testing (some past, some future)
INSERT INTO bookings (booking_reference, room_id, guest_id, check_in_date, check_out_date, number_of_nights, total_price, booking_status) VALUES
-- Past bookings (completed) - Ethiopian calendar dates converted to Gregorian
('HB240101001', 1, 1, '2024-01-15', '2024-01-18', 3, 7500.00, 'COMPLETED'),
('HB240102002', 5, 2, '2024-02-10', '2024-02-12', 2, 5000.00, 'COMPLETED'),
('HB240103003', 9, 3, '2024-03-05', '2024-03-08', 3, 16500.00, 'COMPLETED'),

-- Current/Future bookings (confirmed)
('HB250101004', 2, 4, '2025-01-15', '2025-01-17', 2, 5000.00, 'CONFIRMED'),
('HB250102005', 6, 5, '2025-02-20', '2025-02-23', 3, 11400.00, 'CONFIRMED'),
('HB250103006', 10, 6, '2025-03-10', '2025-03-15', 5, 27500.00, 'CONFIRMED'),
('HB250104008', 7, 7, '2025-04-05', '2025-04-08', 3, 11400.00, 'CONFIRMED'),
('HB250105009', 11, 8, '2025-05-12', '2025-05-16', 4, 22000.00, 'CONFIRMED'),

-- Cancelled booking example
('HB250104007', 3, 9, '2025-01-25', '2025-01-28', 3, 7500.00, 'CANCELLED');

-- Verify the data was inserted correctly
SELECT 'Rooms created:' as info, COUNT(*) as count FROM rooms;
SELECT 'Guests created:' as info, COUNT(*) as count FROM guests;
SELECT 'Bookings created:' as info, COUNT(*) as count FROM bookings;

-- Show sample data
SELECT 'Sample Ethiopian Rooms:' as info;
SELECT room_number, room_type, capacity, price_per_night FROM rooms LIMIT 5;

SELECT 'Sample Ethiopian Guests:' as info;
SELECT first_name, last_name, email FROM guests LIMIT 5;

SELECT 'Sample Ethiopian Bookings:' as info;
SELECT b.booking_reference, r.room_number, g.first_name, g.last_name, 
       b.check_in_date, b.check_out_date, b.booking_status, b.total_price
FROM bookings b
JOIN rooms r ON b.room_id = r.id
JOIN guests g ON b.guest_id = g.id
LIMIT 5;

-- Show pricing in Ethiopian Birr
SELECT 'Room Pricing in Ethiopian Birr (ETB):' as info;
SELECT room_type, 
       CONCAT(FORMAT(MIN(price_per_night), 2), ' ETB') as min_price,
       CONCAT(FORMAT(MAX(price_per_night), 2), ' ETB') as max_price,
       COUNT(*) as room_count
FROM rooms 
GROUP BY room_type
ORDER BY MIN(price_per_night);