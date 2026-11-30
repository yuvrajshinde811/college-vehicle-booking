-- College Vehicle Booking System - MySQL Schema
-- Database: college_vehicle_booking

CREATE DATABASE IF NOT EXISTS college_vehicle_booking
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE college_vehicle_booking;

-- 1. Users table (Staff, Admin, Driver accounts)
CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NULL UNIQUE,
    department    VARCHAR(80)  NULL,
    role          ENUM('STAFF', 'ADMIN', 'DRIVER') NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Vehicles table
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id          INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_number      VARCHAR(25) NOT NULL UNIQUE,
    vehicle_model       VARCHAR(80) NOT NULL,
    vehicle_type        VARCHAR(40) NOT NULL,
    seating_capacity    INT         NOT NULL CHECK (seating_capacity > 0),
    availability_status ENUM('AVAILABLE', 'IN_USE', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    created_at          TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Drivers table (linked optionally to users table for driver login)
CREATE TABLE IF NOT EXISTS drivers (
    driver_id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT          NULL UNIQUE,
    driver_name         VARCHAR(100) NOT NULL,
    phone_number        VARCHAR(20)  NOT NULL,
    license_number      VARCHAR(40)  NOT NULL UNIQUE,
    availability_status ENUM('AVAILABLE', 'ON_TRIP', 'UNAVAILABLE') NOT NULL DEFAULT 'AVAILABLE',
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drivers_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE SET NULL
);

-- 4. Vehicle Booking Requests table
CREATE TABLE IF NOT EXISTS vehicle_requests (
    request_id      INT AUTO_INCREMENT PRIMARY KEY,
    staff_id        INT          NOT NULL,
    destination     VARCHAR(150) NOT NULL,
    travel_date     DATE         NOT NULL,
    travel_time     TIME         NOT NULL,
    purpose         VARCHAR(255) NOT NULL,
    passenger_count INT          NOT NULL CHECK (passenger_count > 0),
    request_status  ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    admin_remarks   VARCHAR(255) NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_requests_staff
        FOREIGN KEY (staff_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- 5. Trips table (created when Admin allocates a vehicle & driver to an approved request)
CREATE TABLE IF NOT EXISTS trips (
    trip_id     INT AUTO_INCREMENT PRIMARY KEY,
    request_id  INT          NOT NULL UNIQUE,
    driver_id   INT          NOT NULL,
    vehicle_id  INT          NOT NULL,
    start_time  DATETIME     NULL,
    end_time    DATETIME     NULL,
    distance_km DECIMAL(8,2) NULL,
    trip_status ENUM('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trips_request
        FOREIGN KEY (request_id) REFERENCES vehicle_requests(request_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_trips_driver
        FOREIGN KEY (driver_id) REFERENCES drivers(driver_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_trips_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id)
        ON DELETE RESTRICT
);
