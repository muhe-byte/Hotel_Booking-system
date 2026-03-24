-- Hotel Room Booking System - Test Queries
-- Use these queries to test the availability checking logic

-- 1. Test the core availability query (rooms NOT booked during a date range)
-- This query finds rooms available from 2025-02-01 to 2025-02-05
SELECT r.* FROM rooms r 
WHERE r.room_type = 'Standard'  -- Optional: filter by room type
AND r.is_active = TRUE
AND r.id NOT IN (
    SELECT DISTINCT b.room_id 
    FROM bookings b 
    WHERE b.booking_status = 'CONFIRMED'
    AND NOT (b.check_out_date <= '2025-02-01' OR b.check_in_date >= '2025-02-05')
)
ORDER BY r.price_per_night ASC;

-- 2. Test availability for all room types (no filter)
SELECT r.* FROM rooms r 
WHERE r.is_active = TRUE
AND r.id NOT IN (
    SELECT DISTINCT b.room_id 
    FROM bookings b 
    WHERE b.booking_status = 'CONFIRMED'
    AND NOT (b.check_out_date <= '2025-02-01' OR b.check_in_date >= '2025-02-05')
)
ORDER BY r.room_type, r.price_per_night ASC;

-- 3. Check what bookings exist for a specific date range
SELECT b.booking_reference, r.room_number, r.room_type,
       b.check_in_date, b.check_out_date, b.booking_status
FROM bookings b
JOIN rooms r ON b.room_id = r.id
WHERE b.booking_status = 'CONFIRMED'
AND NOT (b.check_out_date <= '2025-02-01' OR b.check_in_date >= '2025-02-05')
ORDER BY b.check_in_date;

-- 4. Test room availability for different date ranges
-- Available rooms for January 2025
SELECT COUNT(*) as available_rooms, 'January 2025' as period
FROM rooms r 
WHERE r.is_active = TRUE
AND r.id NOT IN (
    SELECT DISTINCT b.room_id 
    FROM bookings b 
    WHERE b.booking_status = 'CONFIRMED'
    AND NOT (b.check_out_date <= '2025-01-01' OR b.check_in_date >= '2025-01-31')
);

-- Available rooms for February 2025
SELECT COUNT(*) as available_rooms, 'February 2025' as period
FROM rooms r 
WHERE r.is_active = TRUE
AND r.id NOT IN (
    SELECT DISTINCT b.room_id 
    FROM bookings b 
    WHERE b.booking_status = 'CONFIRMED'
    AND NOT (b.check_out_date <= '2025-02-01' OR b.check_in_date >= '2025-02-28')
);

-- 5. Room availability by type
SELECT r.room_type, COUNT(*) as total_rooms,
       COUNT(*) - COALESCE(booked.booked_count, 0) as available_rooms
FROM rooms r
LEFT JOIN (
    SELECT r2.room_type, COUNT(DISTINCT b.room_id) as booked_count
    FROM bookings b
    JOIN rooms r2 ON b.room_id = r2.id
    WHERE b.booking_status = 'CONFIRMED'
    AND NOT (b.check_out_date <= '2025-02-01' OR b.check_in_date >= '2025-02-05')
    GROUP BY r2.room_type
) booked ON r.room_type = booked.room_type
WHERE r.is_active = TRUE
GROUP BY r.room_type
ORDER BY r.room_type;

-- 6. Test double-booking prevention
-- This should show if any room has overlapping bookings (should return 0 rows)
SELECT r.room_number, b1.booking_reference as booking1, b2.booking_reference as booking2,
       b1.check_in_date as checkin1, b1.check_out_date as checkout1,
       b2.check_in_date as checkin2, b2.check_out_date as checkout2
FROM bookings b1
JOIN bookings b2 ON b1.room_id = b2.room_id AND b1.id != b2.id
JOIN rooms r ON b1.room_id = r.id
WHERE b1.booking_status = 'CONFIRMED' AND b2.booking_status = 'CONFIRMED'
AND NOT (b1.check_out_date <= b2.check_in_date OR b1.check_in_date >= b2.check_out_date);

-- 7. Booking statistics
SELECT 
    COUNT(*) as total_bookings,
    COUNT(CASE WHEN booking_status = 'CONFIRMED' THEN 1 END) as confirmed_bookings,
    COUNT(CASE WHEN booking_status = 'CANCELLED' THEN 1 END) as cancelled_bookings,
    COUNT(CASE WHEN booking_status = 'COMPLETED' THEN 1 END) as completed_bookings,
    AVG(total_price) as average_booking_value,
    AVG(number_of_nights) as average_stay_length
FROM bookings;

-- 8. Revenue by room type
SELECT r.room_type, 
       COUNT(b.id) as total_bookings,
       SUM(b.total_price) as total_revenue,
       AVG(b.total_price) as average_booking_value
FROM bookings b
JOIN rooms r ON b.room_id = r.id
WHERE b.booking_status IN ('CONFIRMED', 'COMPLETED')
GROUP BY r.room_type
ORDER BY total_revenue DESC;

-- 9. Test connection and basic functionality
SELECT 'Database connection test' as test_name, NOW() as current_time;
SELECT 'Total rooms in system' as info, COUNT(*) as count FROM rooms WHERE is_active = TRUE;
SELECT 'Active bookings' as info, COUNT(*) as count FROM bookings WHERE booking_status = 'CONFIRMED';