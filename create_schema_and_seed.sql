-- create_schema_and_seed.sql
-- Full schema for POS Rental System (MySQL)
-- Run this after creating the database `pos_rental_system`.
-- Example: mysql -u root -p pos_rental_system < create_schema_and_seed.sql

SET FOREIGN_KEY_CHECKS = 0;

-- Users table (customers and admins)
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  first_name VARCHAR(120),
  last_name VARCHAR(120),
  email VARCHAR(200) NOT NULL UNIQUE,
  password VARCHAR(255),
  phone VARCHAR(50),
  birth_date DATE,
  shop_type VARCHAR(100),
  street VARCHAR(255),
  subdistrict VARCHAR(120),
  district VARCHAR(120),
  province VARCHAR(100),
  postal_code VARCHAR(20),
  role VARCHAR(50) NOT NULL DEFAULT 'ROLE_CUSTOMER',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE IF NOT EXISTS products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sku VARCHAR(80) NOT NULL UNIQUE,
  name VARCHAR(255) NOT NULL,
  price_for_rent DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  price_for_purchase DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  deposit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  category VARCHAR(80),
  description TEXT,
  stock INT NOT NULL DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Promotions table
CREATE TABLE IF NOT EXISTS promotions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(80),
  description VARCHAR(255),
  discount_percent DECIMAL(5,4) DEFAULT 0.0,
  active TINYINT(1) DEFAULT 1,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  sub_total DECIMAL(12,2) DEFAULT 0.00,
  discount DECIMAL(12,2) DEFAULT 0.00,
  tax DECIMAL(12,2) DEFAULT 0.00,
  deposit DECIMAL(12,2) DEFAULT 0.00,
  total DECIMAL(12,2) DEFAULT 0.00,
  status VARCHAR(50) DEFAULT 'PENDING',
  rental TINYINT(1) DEFAULT 0,
  rental_months INT DEFAULT 0,
  payment_method VARCHAR(80),
  billing_address TEXT,
  shipping_address TEXT,
  FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Order items (line items)
CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT,
  product_id BIGINT,
  quantity INT DEFAULT 1,
  unit_price DECIMAL(12,2) DEFAULT 0.00,
  total_price DECIMAL(12,2) DEFAULT 0.00,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
);

-- Rental bookings to check availability (one row per booked product period)
CREATE TABLE IF NOT EXISTS rental_bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_item_id BIGINT,
  product_id BIGINT,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  status VARCHAR(50) DEFAULT 'BOOKED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (order_item_id) REFERENCES order_items(id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Payments table (simple record)
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT,
  amount DECIMAL(12,2) DEFAULT 0.00,
  method VARCHAR(100),
  paid_at DATETIME,
  status VARCHAR(50) DEFAULT 'PENDING',
  reference VARCHAR(200),
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- Reports / Customer issues
CREATE TABLE IF NOT EXISTS reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT,
  product_id BIGINT,
  title VARCHAR(255),
  description TEXT,
  media_url TEXT,
  status VARCHAR(50) DEFAULT 'OPEN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
);

-- Dispatch/Return events (simple)
CREATE TABLE IF NOT EXISTS dispatch_returns (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT,
  event_type VARCHAR(20), -- DISPATCH or RETURN
  status VARCHAR(100),
  notes TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  processed_by BIGINT,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- Repair invoices (for return-damage fees)
CREATE TABLE IF NOT EXISTS repair_invoices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT,
  amount DECIMAL(12,2) DEFAULT 0.00,
  description TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

SET FOREIGN_KEY_CHECKS = 1;

-- ===== Seed sample products (same data as earlier data.sql) =====
INSERT INTO products (sku, name, price_for_rent, price_for_purchase, deposit, category, description, stock) VALUES
('POS_ST_CLOUD','Cloud-Start',1290.00,25800.00,645.00,'CLOUD','Cloud Start package',10),
('POS_PRO_CLOUD','Cloud-Pro',2490.00,49800.00,1245.00,'CLOUD','Cloud Pro package',5),
('POS_ENT_CLOUD','Cloud-Enterprise',5490.00,109800.00,2745.00,'CLOUD','Cloud Enterprise package',2),
('POS_ST_MPOS','mPOS-Start',299.00,2990.00,149.50,'MPOS','mPOS Start',20),
('POS_PRO_MPOS','mPOS-Pro',499.00,4990.00,249.50,'MPOS','mPOS Pro',15),
('POS_ENT_MPOS','mPOS-Enterprise',1490.00,29800.00,745.00,'MPOS','mPOS Enterprise',5),
('POS_ST_KIOSK','Kiosk-Start',2990.00,42900.00,1495.00,'KIOSK','Kiosk Start',4),
('POS_PRO_KIOSK','Kiosk-Pro',3990.00,57900.00,1995.00,'KIOSK','Kiosk Pro',3),
('POS_ENT_KIOSK','Kiosk-Enterprise',6190.00,8990.00,3095.00,'KIOSK','Kiosk Enterprise',1),
('POS_ST_TABL','Tablet-Start',1990.00,19900.00,995.00,'TABLET','Tablet Start',6),
('POS_PRO_TABL','Tablet-Pro',2990.00,34900.00,1495.00,'TABLET','Tablet Pro',4),
('POS_ENT_TABL','Tablet-Enterprise',4890.00,59900.00,2445.00,'TABLET','Tablet Enterprise',2)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- ===== Seed promotions for rental durations (used in checkout logic)
INSERT INTO promotions (code, description, discount_percent, active) VALUES
('RENT_1M','Rental 1 month - 0% discount',0.0000,1),
('RENT_3M','Rental 3 months - 3% discount',0.0300,1),
('RENT_6M','Rental 6 months - 5% discount',0.0500,1),
('RENT_12M','Rental 12 months -10% discount',0.1000,1)
ON DUPLICATE KEY UPDATE description=VALUES(description), discount_percent=VALUES(discount_percent);

-- Note: Admin user is created by the Spring Boot DataInitializer on application startup.

-- End of script
