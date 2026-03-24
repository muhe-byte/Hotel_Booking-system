-- Insert sample room data for testing
INSERT INTO rooms (room_number, room_type, capacity, price_per_night, description, amenities, is_active) VALUES
-- Standard Rooms
('101', 'Standard', 2, 89.99, 'Comfortable standard room with city view', 'Free WiFi, Air Conditioning, TV, Mini Fridge', TRUE),
('102', 'Standard', 2, 89.99, 'Comfortable standard room with city view', 'Free WiFi, Air Conditioning, TV, Mini Fridge', TRUE),
('103', 'Standard', 2, 89.99, 'Comfortable standard room with city view', 'Free WiFi, Air Conditioning, TV, Mini Fridge', TRUE),
('104', 'Standard', 2, 89.99, 'Comfortable standard room with city view', 'Free WiFi, Air Conditioning, TV, Mini Fridge', TRUE),
('105', 'Standard', 2, 89.99, 'Comfortable standard room with city view', 'Free WiFi, Air Conditioning, TV, Mini Fridge', TRUE),

-- Deluxe Rooms
('201', 'Deluxe', 2, 129.99, 'Spacious deluxe room with premium amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine', TRUE),
('202', 'Deluxe', 2, 129.99, 'Spacious deluxe room with premium amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine', TRUE),
('203', 'Deluxe', 2, 129.99, 'Spacious deluxe room with premium amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine', TRUE),
('204', 'Deluxe', 2, 129.99, 'Spacious deluxe room with premium amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine', TRUE),

-- Suite Rooms
('301', 'Suite', 4, 199.99, 'Luxury suite with separate living area', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine, Balcony, Jacuzzi', TRUE),
('302', 'Suite', 4, 199.99, 'Luxury suite with separate living area', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine, Balcony, Jacuzzi', TRUE),
('303', 'Suite', 4, 199.99, 'Luxury suite with separate living area', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine, Balcony, Jacuzzi', TRUE),

-- Executive Rooms
('401', 'Executive', 2, 159.99, 'Executive room with business amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine, Work Desk, Business Center Access', TRUE),
('402', 'Executive', 2, 159.99, 'Executive room with business amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine, Work Desk, Business Center Access', TRUE),
('403', 'Executive', 2, 159.99, 'Executive room with business amenities', 'Free WiFi, Air Conditioning, Smart TV, Mini Bar, Coffee Machine, Work Desk, Business Center Access', TRUE);

-- Insert sample guest data for testing
INSERT INTO guests (first_name, last_name, email, phone, address) VALUES
('John', 'Smith', 'john.smith@email.com', '+1-555-0101', '123 Main St, New York, NY 10001'),
('Sarah', 'Johnson', 'sarah.johnson@email.com', '+1-555-0102', '456 Oak Ave, Los Angeles, CA 90210'),
('Michael', 'Brown', 'michael.brown@email.com', '+1-555-0103', '789 Pine Rd, Chicago, IL 60601'),
('Emily', 'Davis', 'emily.davis@email.com', '+1-555-0104', '321 Elm St, Houston, TX 77001'),
('David', 'Wilson', 'david.wilson@email.com', '+1-555-0105', '654 Maple Dr, Phoenix, AZ 85001');

-- Insert sample booking data for testing (some past, some future)
INSERT INTO bookings (booking_reference, room_id, guest_id, check_in_date, check_out_date, number_of_nights, total_price, booking_status) VALUES
-- Past bookings (completed)
('HB240101001', 1, 1, '2024-01-15', '2024-01-18', 3, 269.97, 'COMPLETED'),
('HB240102002', 5, 2, '2024-02-10', '2024-02-12', 2, 179.98, 'COMPLETED'),
('HB240103003', 9, 3, '2024-03-05', '2024-03-08', 3, 389.97, 'COMPLETED'),

-- Current/Future bookings (confirmed)
('HB250101004', 2, 4, '2025-01-15', '2025-01-17', 2, 179.98, 'CONFIRMED'),
('HB250102005', 6, 5, '2025-02-20', '2025-02-23', 3, 389.97, 'CONFIRMED'),
('HB250103006', 10, 1, '2025-03-10', '2025-03-15', 5, 999.95, 'CONFIRMED'),

-- Cancelled booking example
('HB250104007', 3, 2, '2025-01-25', '2025-01-28', 3, 269.97, 'CANCELLED');