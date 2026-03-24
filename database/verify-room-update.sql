-- Verification Script for Ethiopian Room Database Update
-- Run this after executing update-ethiopian-rooms.sql

USE hotel_booking;

-- ========================================
-- VERIFICATION QUERIES
-- ========================================

SELECT '========================================' as separator;
SELECT 'ETHIOPIAN HOTEL ROOM INVENTORY REPORT' as title;
SELECT '========================================' as separator;

-- 1. Room Type Summary
SELECT 'ROOM TYPE SUMMARY' as section;
SELECT '=================' as separator;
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

-- 2. All Active Rooms
SELECT '' as spacer;
SELECT 'ALL ACTIVE ROOMS' as section;
SELECT '================' as separator;
SELECT 
    room_number as 'Room #',
    room_type as 'Ethiopian Type',
    capacity as 'Guests',
    CONCAT(FORMAT(price_per_night, 2), ' ETB') as 'Price/Night',
    LEFT(description, 40) as 'Description Preview'
FROM rooms 
WHERE is_active = TRUE
ORDER BY 
    CASE room_type
        WHEN 'Habesha Standard' THEN 1
        WHEN 'Simien Mountain View' THEN 2
        WHEN 'Sheba Deluxe' THEN 3
        WHEN 'Axum Executive' THEN 4
        WHEN 'Lalibela Suite' THEN 5
        WHEN 'King''s Presidential' THEN 6
        ELSE 7
    END,
    room_number;

-- 3. New Rooms Added (those with higher room numbers)
SELECT '' as spacer;
SELECT 'NEWLY ADDED ROOMS' as section;
SELECT '=================' as separator;
SELECT 
    room_number as 'New Room #',
    room_type as 'Ethiopian Type',
    capacity as 'Capacity',
    CONCAT(FORMAT(price_per_night, 2), ' ETB') as 'Price/Night',
    LEFT(description, 50) as 'Description'
FROM rooms 
WHERE room_number IN ('106', '107', '108', '205', '206', '207', '304', '305', '404', '405', '501', '502', '601', '602')
ORDER BY room_number;

-- 4. Price Range Analysis
SELECT '' as spacer;
SELECT 'PRICE RANGE ANALYSIS (ETB)' as section;
SELECT '==========================' as separator;
SELECT 
    'Budget (Under 3000 ETB)' as 'Price Category',
    COUNT(*) as 'Room Count',
    GROUP_CONCAT(DISTINCT room_type) as 'Room Types'
FROM rooms 
WHERE is_active = TRUE AND price_per_night < 3000
UNION ALL
SELECT 
    'Mid-Range (3000-5000 ETB)' as 'Price Category',
    COUNT(*) as 'Room Count',
    GROUP_CONCAT(DISTINCT room_type) as 'Room Types'
FROM rooms 
WHERE is_active = TRUE AND price_per_night BETWEEN 3000 AND 5000
UNION ALL
SELECT 
    'Luxury (5000-7000 ETB)' as 'Price Category',
    COUNT(*) as 'Room Count',
    GROUP_CONCAT(DISTINCT room_type) as 'Room Types'
FROM rooms 
WHERE is_active = TRUE AND price_per_night BETWEEN 5000 AND 7000
UNION ALL
SELECT 
    'Premium (Over 7000 ETB)' as 'Price Category',
    COUNT(*) as 'Room Count',
    GROUP_CONCAT(DISTINCT room_type) as 'Room Types'
FROM rooms 
WHERE is_active = TRUE AND price_per_night > 7000;

-- 5. Capacity Analysis
SELECT '' as spacer;
SELECT 'ROOM CAPACITY ANALYSIS' as section;
SELECT '======================' as separator;
SELECT 
    capacity as 'Guest Capacity',
    COUNT(*) as 'Number of Rooms',
    GROUP_CONCAT(DISTINCT room_type) as 'Room Types Available',
    CONCAT(FORMAT(MIN(price_per_night), 2), ' - ', FORMAT(MAX(price_per_night), 2), ' ETB') as 'Price Range'
FROM rooms 
WHERE is_active = TRUE
GROUP BY capacity
ORDER BY capacity;

-- 6. Ethiopian Guest Data
SELECT '' as spacer;
SELECT 'ETHIOPIAN GUEST DATABASE' as section;
SELECT '========================' as separator;
SELECT 
    COUNT(*) as 'Total Ethiopian Guests',
    COUNT(DISTINCT SUBSTRING_INDEX(address, '፣', -1)) as 'Different Regions'
FROM guests;

-- Show sample Ethiopian guests
SELECT 'Sample Ethiopian Guests:' as info;
SELECT 
    first_name as 'First Name (Amharic)',
    last_name as 'Last Name (Amharic)', 
    email as 'Email',
    phone as 'Phone',
    SUBSTRING_INDEX(address, '፣', -1) as 'Region'
FROM guests 
WHERE address LIKE '%ኢትዮጵያ%'
LIMIT 10;

-- 7. Booking Status
SELECT '' as spacer;
SELECT 'BOOKING STATUS OVERVIEW' as section;
SELECT '=======================' as separator;
SELECT 
    booking_status as 'Status',
    COUNT(*) as 'Count',
    CONCAT(FORMAT(SUM(total_price), 2), ' ETB') as 'Total Value'
FROM bookings
GROUP BY booking_status;

-- 8. Revenue Analysis
SELECT '' as spacer;
SELECT 'REVENUE POTENTIAL ANALYSIS' as section;
SELECT '==========================' as separator;
SELECT 
    room_type as 'Ethiopian Room Type',
    COUNT(*) as 'Rooms Available',
    CONCAT(FORMAT(AVG(price_per_night), 2), ' ETB') as 'Avg Nightly Rate',
    CONCAT(FORMAT(COUNT(*) * AVG(price_per_night), 2), ' ETB') as 'Max Daily Revenue',
    CONCAT(FORMAT(COUNT(*) * AVG(price_per_night) * 30, 2), ' ETB') as 'Max Monthly Revenue'
FROM rooms 
WHERE is_active = TRUE
GROUP BY room_type
ORDER BY AVG(price_per_night) DESC;

-- 9. Summary Statistics
SELECT '' as spacer;
SELECT 'SUMMARY STATISTICS' as section;
SELECT '==================' as separator;
SELECT 'Total Active Rooms' as 'Metric', COUNT(*) as 'Value' FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Room Types' as 'Metric', COUNT(DISTINCT room_type) as 'Value' FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Guest Capacity' as 'Metric', SUM(capacity) as 'Value' FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Average Room Price (ETB)' as 'Metric', ROUND(AVG(price_per_night), 2) as 'Value' FROM rooms WHERE is_active = TRUE
UNION ALL
SELECT 'Total Ethiopian Guests' as 'Metric', COUNT(*) as 'Value' FROM guests
UNION ALL
SELECT 'Total Bookings' as 'Metric', COUNT(*) as 'Value' FROM bookings;

SELECT '' as spacer;
SELECT '========================================' as separator;
SELECT 'VERIFICATION COMPLETE' as status;
SELECT 'Ethiopian Hotel Database Successfully Updated!' as message;
SELECT '========================================' as separator;