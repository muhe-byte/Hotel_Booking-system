-- Update Tewahedo Presidential to King's Presidential
-- This avoids religious references while maintaining luxury branding

-- Update room type name in rooms table
UPDATE rooms 
SET room_type = 'King''s Presidential',
    description = REPLACE(description, 'Ethiopian Orthodox heritage', 'Ethiopian royal heritage'),
    description = REPLACE(description, 'celebrating Ethiopian Orthodox heritage', 'celebrating Ethiopian royal heritage')
WHERE room_type = 'Tewahedo Presidential';

-- Verify the update
SELECT 
    room_number,
    room_type,
    capacity,
    price_per_night,
    description,
    is_active
FROM rooms
WHERE room_type = 'King''s Presidential'
ORDER BY room_number;

-- Expected results:
-- Room 501: King's Presidential, 8 guests, ETB 8,500
-- Room 502: King's Presidential, 6 guests, ETB 7,800