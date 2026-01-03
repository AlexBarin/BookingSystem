-- =========================
-- HOTELS
-- =========================

INSERT INTO hotels (id, name, address)
VALUES
    (1, 'Grand Palace Hotel', 'New York, 5th Avenue 10'),
    (2, 'Sea Breeze Resort', 'Miami Beach, Ocean Drive 22');

-- IMPORTANT (H2 + IDENTITY): when seeding explicit IDs, bump the identity counter,
-- otherwise the next INSERT with default/auto id can try to reuse 1 and fail.
ALTER TABLE hotels ALTER COLUMN id RESTART WITH 3;

-- =========================
-- ROOMS FOR HOTEL 1
-- =========================

INSERT INTO rooms (id, hotel_id, number, available, times_booked)
VALUES
    (1, 1, '101', TRUE, 0),
    (2, 1, '102', TRUE, 0),
    (3, 1, '103', TRUE, 0);

-- =========================
-- ROOMS FOR HOTEL 2
-- =========================

INSERT INTO rooms (id, hotel_id, number, available, times_booked)
VALUES
    (4, 2, '201', TRUE, 0),
    (5, 2, '202', TRUE, 0),
    (6, 2, '203', TRUE, 0);

-- Same reason as above
ALTER TABLE rooms ALTER COLUMN id RESTART WITH 7;


-- =========================
-- ROOM_RESERVATIONS (demo)
-- =========================

INSERT INTO room_reservations (id, room_id, start_date, end_date, status, request_id, created_at)
VALUES
    (1, 1, '2035-01-01', '2035-01-05', 'CONFIRMED', 'seed-res-1', CURRENT_TIMESTAMP());

ALTER TABLE room_reservations ALTER COLUMN id RESTART WITH 2;

-- keep demo statistics consistent
UPDATE rooms SET times_booked = 1 WHERE id = 1;
