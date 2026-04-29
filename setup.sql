CREATE DATABASE IF NOT EXISTS ticketdb;
USE ticketdb;

-- Drop old tables cleanly (order matters due to foreign keys)
DROP TABLE IF EXISTS seats;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS users;

-- Users table with role
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('admin', 'user') DEFAULT 'user',
    created_at DATETIME DEFAULT NOW()
);

-- Events table with full details
CREATE TABLE events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    duration_minutes INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    created_at DATETIME DEFAULT NOW()
);

-- Seats table
CREATE TABLE seats (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    seat_number INT NOT NULL,
    status ENUM('AVAILABLE', 'LOCKED', 'BOOKED') DEFAULT 'AVAILABLE',
    locked_by VARCHAR(50),
    locked_at DATETIME,
    booked_by VARCHAR(50),
    FOREIGN KEY (event_id) REFERENCES events(id)
);

-- Insert default admin
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin');

-- Insert default test user
INSERT INTO users (username, password, role) VALUES ('shorya', '1234', 'user');
