-- College Vehicle Booking System - Sample Seed Data (Idempotent)
-- Demo credentials (passwords are PBKDF2WithHmacSHA256 hashed):
--   Admin  : admin   / admin123
--   Staff  : staff1  / staff123   (and staff2 / staff123)
--   Driver : driver1 / driver123  (and driver2 / driver123)

USE college_vehicle_booking;

-- 1. Users (skip existing usernames/emails)
INSERT IGNORE INTO users (username, password_hash, full_name, email, department, role, active) VALUES
('admin',   'oAigLD1JQm/TnHn6SideTg==:yXqL4V3L7NJI59pSaqraxmGPF0Bh1ZCaR4wQz1IXTYM=', 'Dr. Rajesh Kulkarni', 'admin@college.edu',   'Transport Office', 'ADMIN',  TRUE),
('staff1',  'THn4lqSOD6uXmHeoDreImg==:IFCL8P4LffUtmiqeLt8I5Q/Zp9rnQQo2ro1MxfvkqCA=', 'Prof. Sneha Patil',   'sneha@college.edu',   'MCA Department',   'STAFF',  TRUE),
('staff2',  '2m+rB3BPxDNdCgqCUeCq7w==:fO+GpYulCikuuP4GxOtMFr3gmmIJZlCX+NFsntpEUxY=', 'Prof. Amit Deshmukh', 'amit@college.edu',    'Computer Science', 'STAFF',  TRUE),
('driver1', '4/QnC7Up5zCuFcQi4N5eSw==:xyWxhtgf4ZvoH4bM29Lvd/8zXXQCHttZtxuDUkdPuG0=', 'Ramesh Shinde',       'ramesh@college.edu',  'Transport',        'DRIVER', TRUE),
('driver2', '+Kk/d6qM3a+PoEuaPqu9Yg==:WHXMZMOm+Zu5rI2vCpgmlgeeiFeY17dvY+Y7oLUtMBU=', 'Suresh Jadhav',       'suresh@college.edu',  'Transport',        'DRIVER', TRUE);

-- 2. Vehicles (skip existing vehicle_number)
INSERT IGNORE INTO vehicles (vehicle_number, vehicle_model, vehicle_type, seating_capacity, availability_status) VALUES
('MH12CV1001', 'Tata Starbus',         'Bus',   32, 'AVAILABLE'),
('MH12CV1002', 'Force Traveller',      'Van',   14, 'AVAILABLE'),
('MH12CV1003', 'Toyota Innova Crysta', 'SUV',    7, 'AVAILABLE'),
('MH12CV1004', 'Maruti Dzire',         'Sedan',  4, 'MAINTENANCE');

-- 3. Drivers (resolve user_id by username; skip existing license_number/user_id)
INSERT IGNORE INTO drivers (user_id, driver_name, phone_number, license_number, availability_status)
SELECT u.user_id, 'Ramesh Shinde', '9822011223', 'MH1220180045123', 'AVAILABLE'
FROM users u
WHERE u.username = 'driver1';

INSERT IGNORE INTO drivers (user_id, driver_name, phone_number, license_number, availability_status)
SELECT u.user_id, 'Suresh Jadhav', '9822044556', 'MH1220190078456', 'AVAILABLE'
FROM users u
WHERE u.username = 'driver2';

-- 4. Vehicle Booking Requests (resolve staff_id by username; skip duplicates)
INSERT INTO vehicle_requests (staff_id, destination, travel_date, travel_time, purpose, passenger_count, request_status, admin_remarks)
SELECT u.user_id, 'Savitribai Phule Pune University', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:30:00',
       'MCA Syllabus Board Meeting', 4, 'APPROVED', 'Approved for official meeting'
FROM users u
WHERE u.username = 'staff1'
  AND NOT EXISTS (
      SELECT 1 FROM vehicle_requests vr
      WHERE vr.staff_id = u.user_id
        AND vr.destination = 'Savitribai Phule Pune University'
        AND vr.purpose = 'MCA Syllabus Board Meeting'
  );

INSERT INTO vehicle_requests (staff_id, destination, travel_date, travel_time, purpose, passenger_count, request_status, admin_remarks)
SELECT u.user_id, 'Hinjewadi IT Park Phase 2', DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00:00',
       'Student Industrial Visit', 12, 'PENDING', NULL
FROM users u
WHERE u.username = 'staff2'
  AND NOT EXISTS (
      SELECT 1 FROM vehicle_requests vr
      WHERE vr.staff_id = u.user_id
        AND vr.destination = 'Hinjewadi IT Park Phase 2'
        AND vr.purpose = 'Student Industrial Visit'
  );

INSERT INTO vehicle_requests (staff_id, destination, travel_date, travel_time, purpose, passenger_count, request_status, admin_remarks)
SELECT u.user_id, 'District Collector Office', DATE_SUB(CURDATE(), INTERVAL 3 DAY), '11:00:00',
       'Scholarship Document Work', 2, 'APPROVED', 'Completed visit'
FROM users u
WHERE u.username = 'staff1'
  AND NOT EXISTS (
      SELECT 1 FROM vehicle_requests vr
      WHERE vr.staff_id = u.user_id
        AND vr.destination = 'District Collector Office'
        AND vr.purpose = 'Scholarship Document Work'
  );

-- 5. Trips (resolve request_id, driver_id, vehicle_id; request_id is UNIQUE so INSERT IGNORE prevents duplicates)
INSERT IGNORE INTO trips (request_id, driver_id, vehicle_id, start_time, end_time, distance_km, trip_status)
SELECT vr.request_id, d.driver_id, v.vehicle_id, NULL, NULL, NULL, 'SCHEDULED'
FROM vehicle_requests vr
JOIN drivers d ON d.license_number = 'MH1220180045123'
JOIN vehicles v ON v.vehicle_number = 'MH12CV1003'
WHERE vr.destination = 'Savitribai Phule Pune University'
  AND vr.purpose = 'MCA Syllabus Board Meeting'
LIMIT 1;

INSERT IGNORE INTO trips (request_id, driver_id, vehicle_id, start_time, end_time, distance_km, trip_status)
SELECT vr.request_id, d.driver_id, v.vehicle_id,
       DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 70 HOUR), 24.50, 'COMPLETED'
FROM vehicle_requests vr
JOIN drivers d ON d.license_number = 'MH1220190078456'
JOIN vehicles v ON v.vehicle_number = 'MH12CV1003'
WHERE vr.destination = 'District Collector Office'
  AND vr.purpose = 'Scholarship Document Work'
LIMIT 1;
