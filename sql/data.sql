USE propertyrentalsdb;

-- ==========================================
-- 1. Features (Master List)
-- ==========================================
INSERT INTO features (id, name, description) VALUES
(1, 'Hardwood Floors', 'Refinished oak hardwood flooring throughout main living areas'),
(2, 'Central Air', 'Central heating and air conditioning'),
(3, 'In-Unit Laundry', 'Full-size washer and dryer inside the unit'),
(4, 'Dishwasher', 'Energy-efficient stainless steel dishwasher'),
(5, 'Garage Parking', 'Covered garage parking space included'),
(6, 'Pet Friendly', 'Cats and small-to-medium dogs allowed with deposit'),
(7, 'Balcony', 'Private outdoor balcony overlooking the courtyard'),
(8, 'Walk-In Closet', 'Spacious primary bedroom walk-in closet');

-- ==========================================
-- 2. Properties
-- ==========================================
INSERT INTO properties (id, address, square_footage, bedrooms, full_baths, half_baths, rent_per_month) VALUES
(1, '3501 University Blvd E, Apt 204, Adelphi, MD 20783', 980, 2, 1, 1, 1850.00),
(2, '7421 Baltimore Ave, Unit 5B, College Park, MD 20740', 1250, 3, 2, 0, 2450.00),
(3, '11200 Georgia Ave, Apt 810, Silver Spring, MD 20902', 750, 1, 1, 0, 1575.00),
(4, '4800 Montgomery Ln, Bethesda, MD 20814', 2100, 4, 2, 1, 3600.00);

-- ==========================================
-- 3. Property-to-Feature Mappings
-- ==========================================
INSERT INTO property_features (property_id, feature_id) VALUES
(1, 2), (1, 3), (1, 4), (1, 7),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 6),
(3, 2), (3, 4), (3, 5), (3, 8),
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5), (4, 6), (4, 8);

-- ==========================================
-- 4. Photos
-- ==========================================
INSERT INTO photos (id, image_url, caption, property_id) VALUES
(1, '/images/prop1-living.jpg', 'Living Room', 1),
(2, '/images/prop1-kitchen.jpg', 'Updated Kitchen', 1),
(3, '/images/prop2-exterior.jpg', 'Front View', 2),
(4, '/images/prop2-bedroom.jpg', 'Primary Bedroom', 2),
(5, '/images/prop3-studio.jpg', 'Open Floor Plan', 3),
(6, '/images/prop4-house.jpg', 'Exterior & Driveway', 4);

-- ==========================================
-- 5. Sample Tenant Inquiry
-- ==========================================
INSERT INTO inquiries (id, property_id, sender_name, sender_email, sender_phone, message, created_at) VALUES
(1, 1, 'Jordan Taylor', 'jordan.taylor@example.com', '301-555-0194', 'Hi, is this apartment available for a move-in next month?', NOW());

-- ==========================================
-- 6. Office Staff Account (Desktop/Admin)
-- ==========================================
-- Note: Replace the placeholder hash with a real BCrypt hash if you add Spring Security later.
INSERT INTO staff_users (id, username, password_hash, full_name, role) VALUES
(1, 'admin', '$2a$10$z3OR3AH2DxUrjI0eka98/OlDwceqG6jG8ub5RnEhz4GRm8sIfO.2a', 'UMGC Office Admin', 'ADMIN'),
(2, 'staff1', '$2a$10$z3OR3AH2DxUrjI0eka98/OlDwceqG6jG8ub5RnEhz4GRm8sIfO.2a', 'Alex Morgan', 'OFFICE_STAFF');