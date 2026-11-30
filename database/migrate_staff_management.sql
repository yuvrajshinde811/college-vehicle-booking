-- Safe, non-destructive migration script for Staff Management
-- Preserves all existing user accounts, vehicles, drivers, booking requests, and trips.

USE college_vehicle_booking;

-- Allow email to be optional (NULL) for staff accounts while keeping UNIQUE for non-null emails.
ALTER TABLE users
    MODIFY COLUMN email VARCHAR(100) NULL;

-- Ensure department and active columns exist if upgrading from an older table structure.
SET @has_dept := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = 'college_vehicle_booking' AND table_name = 'users' AND column_name = 'department'
);
SET @sql_dept := IF(@has_dept = 0,
    'ALTER TABLE users ADD COLUMN department VARCHAR(80) NULL AFTER email',
    'SELECT "department column already exists" AS info');
PREPARE stmt_dept FROM @sql_dept;
EXECUTE stmt_dept;
DEALLOCATE PREPARE stmt_dept;

SET @has_active := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = 'college_vehicle_booking' AND table_name = 'users' AND column_name = 'active'
);
SET @sql_active := IF(@has_active = 0,
    'ALTER TABLE users ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE AFTER role',
    'SELECT "active column already exists" AS info');
PREPARE stmt_active FROM @sql_active;
EXECUTE stmt_active;
DEALLOCATE PREPARE stmt_active;
