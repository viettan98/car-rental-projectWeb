DROP DATABASE IF EXISTS car_rental_db;

CREATE DATABASE car_rental_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE car_rental_db;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    role ENUM('CUSTOMER','ADMIN','STAFF') NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

CREATE TABLE cars (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    license_plate VARCHAR(30) NOT NULL UNIQUE,
    make VARCHAR(60) NOT NULL,
    model VARCHAR(60) NOT NULL,
    category VARCHAR(40) NOT NULL,
    seat_count INT NOT NULL,
    transmission VARCHAR(20) NOT NULL,
    daily_rate DECIMAL(12,2) NOT NULL,
    deposit_amount DECIMAL(12,2) NOT NULL,
    status ENUM('AVAILABLE','UNAVAILABLE') NOT NULL,
    owner_id BIGINT NULL,
    description TEXT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_cars_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    INDEX idx_cars_filter (category, seat_count, transmission, daily_rate, status),
    INDEX idx_cars_owner (owner_id)
) ENGINE=InnoDB;

CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(32) NOT NULL UNIQUE,
    car_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    customer_name VARCHAR(120) NOT NULL,
    customer_email VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(30) NOT NULL,
    pickup_datetime DATETIME NOT NULL,
    return_datetime DATETIME NOT NULL,
    rental_days INT NOT NULL,
    base_rental_cost DECIMAL(12,2) NOT NULL,
    addons_cost DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_rental_cost DECIMAL(12,2) NOT NULL,
    deposit_amount DECIMAL(12,2) NOT NULL,
    selected_addons VARCHAR(255) NULL,
    status ENUM('PENDING','CONFIRMED','ACTIVE','CANCELLED','COMPLETED') NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_bookings_car FOREIGN KEY (car_id) REFERENCES cars(id),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_bookings_car_window (car_id, status, pickup_datetime, return_datetime),
    INDEX idx_bookings_code (booking_code)
) ENGINE=InnoDB;

CREATE TABLE maintenance_blocks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    car_id BIGINT NOT NULL,
    start_datetime DATETIME NOT NULL,
    end_datetime DATETIME NOT NULL,
    reason VARCHAR(255) NOT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_maintenance_car FOREIGN KEY (car_id) REFERENCES cars(id),
    CONSTRAINT fk_maintenance_user FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_maintenance_car_window (car_id, start_datetime, end_datetime)
) ENGINE=InnoDB;

INSERT INTO users (full_name, email, password_hash, phone_number, role, created_at)
VALUES
    ('Fleet Administrator', 'admin@carrental', 'admin123', '0901000001', 'ADMIN', NOW()),
    ('Alex Nguyen', 'customer@carrental', 'customer123', '0901000002', 'CUSTOMER', NOW()),
    ('Minh Tran Driver', 'staff@carrental', 'staff123', '0901000003', 'STAFF', NOW());

INSERT INTO cars (license_plate, make, model, category, seat_count, transmission, daily_rate, deposit_amount, status, owner_id, description, created_at)
VALUES
    ('51A-10101', 'Toyota', 'Corolla Altis', 'SEDAN', 5, 'AUTOMATIC', 45.00, 200.00, 'AVAILABLE', (SELECT id FROM (SELECT id FROM users WHERE email = 'staff@carrental.edu' LIMIT 1) AS u), 'Comfortable compact sedan ideal for city commutes and campus trips.', NOW()),
    ('51A-20202', 'Hyundai', 'Tucson', 'SUV', 5, 'AUTOMATIC', 70.00, 350.00, 'AVAILABLE', NULL, 'Spacious mid-size SUV with smooth highway handling and trunk room.', NOW()),
    ('51A-30303', 'Ford', 'Transit', 'MPV', 8, 'MANUAL', 85.00, 400.00, 'AVAILABLE', NULL, 'Multi-purpose van suited for group travel and equipment transport.', NOW()),
    ('51A-40404', 'Kia', 'Morning', 'HATCHBACK', 4, 'MANUAL', 32.00, 150.00, 'UNAVAILABLE', NULL, 'Fuel-efficient hatchback currently held out of general fleet rotation.', NOW());

INSERT INTO bookings (booking_code, car_id, user_id, customer_name, customer_email, customer_phone, pickup_datetime, return_datetime, rental_days, base_rental_cost, addons_cost, total_rental_cost, deposit_amount, selected_addons, status, created_at, updated_at)
VALUES
    ('BK-SAMPLE01', (SELECT id FROM (SELECT id FROM cars WHERE license_plate = '51A-10101' LIMIT 1) AS c), (SELECT id FROM (SELECT id FROM users WHERE email = 'customer@carrental.edu' LIMIT 1) AS usr), 'Alex Nguyen', 'customer@carrental.edu', '0901000002', '2026-12-20 08:00:00', '2026-12-22 08:00:00', 2, 90.00, 16.00, 106.00, 200.00, 'GPS', 'CONFIRMED', NOW(), NOW());
