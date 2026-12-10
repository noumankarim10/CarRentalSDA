-- CRFMS schema (MySQL 8). Idempotent: safe to run on every start.
CREATE TABLE IF NOT EXISTS branches (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL, city VARCHAR(255) NOT NULL,
  address VARCHAR(255), phone VARCHAR(50), active TINYINT(1) NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS vehicle_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE, description VARCHAR(500),
  daily_rate DECIMAL(12,2) NOT NULL
);
-- Single table for User -> Customer/BranchStaff/Driver/FleetManager/Admin (discriminator: role)
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role VARCHAR(20) NOT NULL,
  full_name VARCHAR(255) NOT NULL, email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL, phone VARCHAR(50), date_of_birth DATE,
  active TINYINT(1) NOT NULL DEFAULT 1, created_at DATETIME(6),
  license_number VARCHAR(100), license_expiry DATE,
  blacklisted TINYINT(1) DEFAULT 0, blacklist_reason VARCHAR(255),
  branch_id BIGINT NULL, available TINYINT(1) NULL, driver_license_no VARCHAR(100),
  FOREIGN KEY (branch_id) REFERENCES branches(id)
);
-- Single table for Vehicle -> Car (discriminator: vehicle_type)
CREATE TABLE IF NOT EXISTS vehicles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  vehicle_type VARCHAR(20) NOT NULL,
  make VARCHAR(255) NOT NULL, model VARCHAR(255) NOT NULL,
  plate_number VARCHAR(50) NOT NULL UNIQUE, model_year INT, color VARCHAR(50),
  transmission VARCHAR(20) NOT NULL,
  category_id BIGINT NOT NULL, branch_id BIGINT NOT NULL,
  daily_rate DECIMAL(12,2) NULL, status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
  odometer_km INT NOT NULL DEFAULT 0, service_interval_km INT NULL,
  photo_url VARCHAR(500), retired TINYINT(1) NOT NULL DEFAULT 0,
  FOREIGN KEY (category_id) REFERENCES vehicle_categories(id),
  FOREIGN KEY (branch_id) REFERENCES branches(id)
);
CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL, vehicle_id BIGINT NOT NULL,
  pickup_branch_id BIGINT NOT NULL, return_branch_id BIGINT NOT NULL,
  start_date DATETIME(6) NOT NULL, end_date DATETIME(6) NOT NULL,
  with_driver TINYINT(1) NOT NULL DEFAULT 0, driver_id BIGINT NULL,
  status VARCHAR(20) NOT NULL, daily_rate DECIMAL(12,2) NOT NULL,
  rent_amount DECIMAL(12,2) NOT NULL, deposit_amount DECIMAL(12,2) NOT NULL,
  deposit_paid TINYINT(1) NOT NULL DEFAULT 0, payment_reference VARCHAR(100),
  agreement_accepted TINYINT(1) NOT NULL DEFAULT 0, agreement_accepted_at DATETIME(6),
  agreement_accepted_by BIGINT NULL,
  picked_up_at DATETIME(6), returned_at DATETIME(6),
  total_billed DECIMAL(12,2), balance_due DECIMAL(12,2), created_at DATETIME(6),
  FOREIGN KEY (customer_id) REFERENCES users(id),
  FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
  FOREIGN KEY (pickup_branch_id) REFERENCES branches(id),
  FOREIGN KEY (return_branch_id) REFERENCES branches(id),
  FOREIGN KEY (driver_id) REFERENCES users(id)
);
-- Single table for Charge -> RentCharge/DriverCharge/LateFine/FuelCharge/MileageCharge/DamageCharge/BranchFee
CREATE TABLE IF NOT EXISTS charges (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  charge_type VARCHAR(20) NOT NULL, booking_id BIGINT NOT NULL,
  description VARCHAR(255), quantity DECIMAL(12,2), unit_price DECIMAL(12,2), amount DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);
CREATE TABLE IF NOT EXISTS inspections (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT NOT NULL, type VARCHAR(20) NOT NULL,
  fuel_percent INT NOT NULL, odometer_km INT NOT NULL, new_damage TINYINT(1) NOT NULL DEFAULT 0,
  notes VARCHAR(1000), photo_paths TEXT, inspected_by VARCHAR(255), created_at DATETIME(6),
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);
CREATE TABLE IF NOT EXISTS maintenance_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  vehicle_id BIGINT NOT NULL, description VARCHAR(255),
  due_date DATE NULL, due_km INT NULL, status VARCHAR(20) NOT NULL,
  cost DECIMAL(12,2), notes VARCHAR(1000), odometer_at_service INT,
  completed_at DATETIME(6), created_at DATETIME(6),
  FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
);
CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL, type VARCHAR(50), message VARCHAR(500) NOT NULL,
  is_read TINYINT(1) NOT NULL DEFAULT 0, ref_key VARCHAR(100), created_at DATETIME(6),
  FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS feedback (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT NOT NULL, customer_id BIGINT NOT NULL,
  rating INT NOT NULL, comment_text VARCHAR(1000), created_at DATETIME(6),
  FOREIGN KEY (booking_id) REFERENCES bookings(id),
  FOREIGN KEY (customer_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS complaints (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL, booking_id BIGINT NULL,
  subject VARCHAR(255) NOT NULL, description TEXT, status VARCHAR(20) NOT NULL,
  resolution VARCHAR(1000), resolved_by VARCHAR(255), created_at DATETIME(6), resolved_at DATETIME(6),
  FOREIGN KEY (customer_id) REFERENCES users(id),
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);
CREATE TABLE IF NOT EXISTS documents (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL, type VARCHAR(20) NOT NULL, status VARCHAR(20) NOT NULL,
  file_path VARCHAR(500), original_name VARCHAR(255), review_note VARCHAR(500),
  reviewed_by VARCHAR(255), uploaded_at DATETIME(6),
  FOREIGN KEY (customer_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS refresh_tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  token VARCHAR(100) NOT NULL UNIQUE, user_id BIGINT NOT NULL,
  expires_at DATETIME(6) NOT NULL, revoked TINYINT(1) NOT NULL DEFAULT 0,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS revoked_tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  jti VARCHAR(100) NOT NULL UNIQUE, expires_at DATETIME(6) NOT NULL
);
