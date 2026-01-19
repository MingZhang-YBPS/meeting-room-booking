-- Schema for Meeting Room Reservation System
-- This file defines the database schema with constraints

-- Meeting Rooms table (already created by JPA, but included for reference)
CREATE TABLE IF NOT EXISTS meeting_rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) NOT NULL UNIQUE,
    has_audio BOOLEAN NOT NULL,
    has_video BOOLEAN NOT NULL,
    capacity INT NOT NULL,
    CONSTRAINT chk_capacity CHECK (capacity >= 1 AND capacity <= 1000)
);

-- Reservations table with time constraint
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (room_id) REFERENCES meeting_rooms(id),
    CONSTRAINT chk_time_order CHECK (start_time < end_time)
);

-- Index for efficient time-based queries
CREATE INDEX idx_room_time ON reservations(room_id, start_time, end_time);
