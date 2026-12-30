-- CREATE DATABASE IF NOT EXISTS propertyrentalsdb;
USE propertyrentalsdb;

-- ==========================================
-- 1. Features (Master List)
-- ==========================================
CREATE TABLE IF NOT EXISTS features (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    PRIMARY KEY (id),
    UNIQUE KEY uk_features_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 2. Properties
-- ==========================================
CREATE TABLE IF NOT EXISTS properties (
    id BIGINT NOT NULL AUTO_INCREMENT,
    address VARCHAR(255) NOT NULL,
    square_footage INT NOT NULL,
    bedrooms INT NOT NULL,
    full_baths INT NOT NULL,
    half_baths INT NOT NULL,
    rent_per_month DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 3. Property-to-Feature Mappings (Join Table)
-- ==========================================
CREATE TABLE IF NOT EXISTS property_features (
    property_id BIGINT NOT NULL,
    feature_id BIGINT NOT NULL,
    PRIMARY KEY (property_id, feature_id),
    CONSTRAINT fk_pf_property
        FOREIGN KEY (property_id) REFERENCES properties (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_pf_feature
        FOREIGN KEY (feature_id) REFERENCES features (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 4. Photos
-- ==========================================
CREATE TABLE IF NOT EXISTS photos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(150),
    property_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_photos_property
        FOREIGN KEY (property_id) REFERENCES properties (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 5. Inquiries
-- ==========================================
CREATE TABLE IF NOT EXISTS inquiries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    sender_email VARCHAR(150) NOT NULL,
    sender_phone VARCHAR(20),
    message VARCHAR(1000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_inquiries_property
        FOREIGN KEY (property_id) REFERENCES properties (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 6. Staff Users
-- ==========================================
CREATE TABLE IF NOT EXISTS staff_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'OFFICE_STAFF',
    PRIMARY KEY (id),
    UNIQUE KEY uk_staff_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;