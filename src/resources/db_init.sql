CREATE DATABASE IF NOT EXISTS sport_court_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sport_court_db;

DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS courts;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    salt VARCHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'STAFF', 'CUSTOMER') DEFAULT 'STAFF',
    phone VARCHAR(20),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE courts (
    court_id INT AUTO_INCREMENT PRIMARY KEY,
    court_name VARCHAR(50) NOT NULL,
    court_type ENUM('BADMINTON', 'FOOTBALL') NOT NULL,
    price_per_hour DECIMAL(10,2) NOT NULL,
    status ENUM('AVAILABLE', 'BOOKED', 'PLAYING') DEFAULT 'AVAILABLE',
    description VARCHAR(200)
);

CREATE TABLE members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100),
    member_type ENUM('REGULAR', 'VIP') DEFAULT 'REGULAR',
    total_spent DECIMAL(12,2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    court_id INT NOT NULL,
    member_id INT,
    customer_name VARCHAR(100),
    customer_phone VARCHAR(20),
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status ENUM('BOOKED', 'PLAYING', 'COMPLETED', 'CANCELLED') DEFAULT 'BOOKED',
    total_amount DECIMAL(10,2),
    booked_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (court_id) REFERENCES courts(court_id),
    FOREIGN KEY (member_id) REFERENCES members(member_id),
    FOREIGN KEY (booked_by) REFERENCES users(user_id)
);

CREATE TABLE invoices (
    invoice_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method ENUM('CASH', 'TRANSFER') DEFAULT 'CASH',
    paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by INT,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

INSERT INTO courts (court_name, court_type, price_per_hour, status, description) VALUES
('San CL1', 'BADMINTON', 80000, 'AVAILABLE', 'San cau long so 1'),
('San CL2', 'BADMINTON', 80000, 'AVAILABLE', 'San cau long so 2'),
('San CL3', 'BADMINTON', 80000, 'AVAILABLE', 'San cau long so 3'),
('San CL4', 'BADMINTON', 80000, 'AVAILABLE', 'San cau long so 4'),
('San CL5', 'BADMINTON', 80000, 'AVAILABLE', 'San cau long so 5'),
('San CL6', 'BADMINTON', 80000, 'AVAILABLE', 'San cau long so 6'),
('San BD1', 'FOOTBALL', 300000, 'AVAILABLE', 'San bong da so 1'),
('San BD2', 'FOOTBALL', 300000, 'AVAILABLE', 'San bong da so 2');

INSERT INTO members (full_name, phone, email, member_type) VALUES
('Nguyen Van A', '0901234567', 'nguyenvana@email.com', 'VIP'),
('Tran Thi B', '0912345678', 'tranthib@email.com', 'REGULAR'),
('Le Van C', '0923456789', 'levanc@email.com', 'REGULAR'),
('Pham Thi D', '0934567890', 'phamthid@email.com', 'VIP'),
('Hoang Van E', '0945678901', 'hoangvane@email.com', 'REGULAR');
