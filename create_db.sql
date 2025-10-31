-- create_db.sql
-- Creates the database and a helper user for local development (XAMPP)
-- Edit username/password below if you prefer using root or another user.

CREATE DATABASE IF NOT EXISTS pos_rental_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Optional: create a dedicated user for this app (uncomment if you want to use it)
-- CREATE USER 'pos_user'@'localhost' IDENTIFIED BY 'pos_pass';
-- GRANT ALL PRIVILEGES ON pos_rental_system.* TO 'pos_user'@'localhost';
-- FLUSH PRIVILEGES;

-- If you use root (XAMPP default), you may skip user creation and use root with its password (often empty on XAMPP).
