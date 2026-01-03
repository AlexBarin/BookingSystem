# Схема БД (H2)

## auth-service
- `users(id, username, password, role, created_at, ...)`

## hotel-service
- `hotels(id, name, address)`
- `rooms(id, hotel_id, number, available, times_booked)`
- `room_reservations(id, room_id, start_date, end_date, status, request_id, created_at)`
  - `request_id` — UNIQUE (идемпотентность)
  - индексы по `room_id`, `room_id+status`, `start_date+end_date`

## booking-service
- `bookings(id, user_id, room_id, start_date, end_date, status, created_at, request_id)`
  - `request_id` — UNIQUE (идемпотентентность на create)
