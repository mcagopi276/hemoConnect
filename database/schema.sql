-- ============================================================================
-- HemoConnect - Smart Blood Donation Network
-- MySQL 8.0+ Normalized Database Schema (22 Tables)
-- ============================================================================
-- Safety & Medical Notice:
-- 1. All demonstration records must be synthetic (no real patient PII/PHI).
-- 2. Component-specific compatibility rules are stored in `blood_compatibility`
--    and require validation by qualified blood-bank professionals.
-- 3. Exact donor coordinates are stored privately for backend Haversine
--    distance computation; only approx_latitude / approx_longitude are exposed
--    on public/hospital maps until donor authorization.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hemoconnect
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE hemoconnect;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Drop in reverse dependency order for clean re-creation in local dev
DROP TABLE IF EXISTS stock_movements;
DROP TABLE IF EXISTS stock_predictions;
DROP TABLE IF EXISTS chatbot_messages;
DROP TABLE IF EXISTS chatbot_conversations;
DROP TABLE IF EXISTS certificates;
DROP TABLE IF EXISTS reward_transactions;
DROP TABLE IF EXISTS donor_rewards;
DROP TABLE IF EXISTS emergency_alerts;
DROP TABLE IF EXISTS campaign_registrations;
DROP TABLE IF EXISTS login_history;
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS blood_inventory;
DROP TABLE IF EXISTS donations;
DROP TABLE IF EXISTS donor_appointments;
DROP TABLE IF EXISTS campaigns;
DROP TABLE IF EXISTS donor_matches;
DROP TABLE IF EXISTS blood_requests;
DROP TABLE IF EXISTS blood_compatibility;
DROP TABLE IF EXISTS hospital_profiles;
DROP TABLE IF EXISTS donor_profiles;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. users: Core authentication & role-based identity table
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL COMMENT 'BCrypt hashed password',
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role ENUM('DONOR', 'HOSPITAL', 'ADMIN') NOT NULL,
    preferred_language ENUM('en', 'hi', 'mr') NOT NULL DEFAULT 'en',
    account_status ENUM('ACTIVE', 'PENDING_VERIFICATION', 'SUSPENDED', 'DEACTIVATED') NOT NULL DEFAULT 'ACTIVE',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until DATETIME NULL,
    last_login_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_phone UNIQUE (phone),
    CONSTRAINT chk_users_failed_attempts CHECK (failed_login_attempts >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_role_status ON users (role, account_status);

-- ----------------------------------------------------------------------------
-- 2. donor_profiles: Donor health screening, availability & privacy-safe geo
-- ----------------------------------------------------------------------------
CREATE TABLE donor_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    donor_code VARCHAR(30) NOT NULL COMMENT 'Public/QR donor identifier (e.g., HC-DNR-2026-0001)',
    blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    date_of_birth DATE NOT NULL,
    gender ENUM('MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY') NOT NULL,
    weight_kg DECIMAL(5,2) NOT NULL,
    address_line VARCHAR(255) NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    latitude DECIMAL(9,6) NOT NULL COMMENT 'Private coordinate used only on backend for Haversine calculation',
    longitude DECIMAL(9,6) NOT NULL COMMENT 'Private coordinate used only on backend for Haversine calculation',
    approx_latitude DECIMAL(7,4) NOT NULL COMMENT 'Coarse/masked coordinate safe for Leaflet map display',
    approx_longitude DECIMAL(7,4) NOT NULL COMMENT 'Coarse/masked coordinate safe for Leaflet map display',
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    emergency_opt_in BOOLEAN NOT NULL DEFAULT TRUE,
    last_donation_date DATE NULL,
    configured_gap_days INT NOT NULL DEFAULT 90 COMMENT 'Initial configurable prototype filter; final eligibility decided by clinicians',
    next_eligible_date DATE NULL,
    screening_status ENUM('PENDING_CLINICAL_SCREENING', 'PROTOTYPE_ELIGIBLE', 'TEMPORARILY_DEFERRED', 'PERMANENTLY_DEFERRED') NOT NULL DEFAULT 'PENDING_CLINICAL_SCREENING',
    deferral_reason VARCHAR(255) NULL,
    deferral_until_date DATE NULL,
    total_donations INT NOT NULL DEFAULT 0,
    qr_token VARCHAR(120) NOT NULL,
    privacy_hide_exact_location BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_donor_user UNIQUE (user_id),
    CONSTRAINT uk_donor_code UNIQUE (donor_code),
    CONSTRAINT uk_donor_qr_token UNIQUE (qr_token),
    CONSTRAINT fk_donor_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_donor_weight CHECK (weight_kg >= 30.00 AND weight_kg <= 250.00),
    CONSTRAINT chk_donor_gap_days CHECK (configured_gap_days >= 14 AND configured_gap_days <= 365),
    CONSTRAINT chk_donor_total_donations CHECK (total_donations >= 0),
    CONSTRAINT chk_donor_lat CHECK (latitude >= -90.000000 AND latitude <= 90.000000),
    CONSTRAINT chk_donor_lng CHECK (longitude >= -180.000000 AND longitude <= 180.000000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_donor_bg_avail ON donor_profiles (blood_group, is_available, screening_status);
CREATE INDEX idx_donor_city_bg ON donor_profiles (city, blood_group);
CREATE INDEX idx_donor_geo ON donor_profiles (latitude, longitude);

-- ----------------------------------------------------------------------------
-- 3. hospital_profiles: Verified hospital & licensed blood bank profiles
-- ----------------------------------------------------------------------------
CREATE TABLE hospital_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    hospital_code VARCHAR(30) NOT NULL,
    hospital_name VARCHAR(180) NOT NULL,
    registration_number VARCHAR(80) NOT NULL COMMENT 'Government/Blood-bank license number',
    hospital_type ENUM('GOVERNMENT', 'PRIVATE', 'CHARITABLE', 'BLOOD_BANK') NOT NULL,
    has_blood_bank BOOLEAN NOT NULL DEFAULT TRUE,
    contact_person_name VARCHAR(120) NOT NULL,
    emergency_phone VARCHAR(20) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    latitude DECIMAL(9,6) NOT NULL,
    longitude DECIMAL(9,6) NOT NULL,
    verification_status ENUM('PENDING', 'VERIFIED', 'REJECTED', 'SUSPENDED') NOT NULL DEFAULT 'PENDING',
    verified_by_admin_id BIGINT NULL,
    verified_at DATETIME NULL,
    rejection_reason VARCHAR(255) NULL,
    low_stock_threshold_units INT NOT NULL DEFAULT 5,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_hospital_user UNIQUE (user_id),
    CONSTRAINT uk_hospital_code UNIQUE (hospital_code),
    CONSTRAINT uk_hospital_reg_no UNIQUE (registration_number),
    CONSTRAINT fk_hospital_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_hospital_verified_by FOREIGN KEY (verified_by_admin_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_hospital_threshold CHECK (low_stock_threshold_units >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_hospital_verification ON hospital_profiles (verification_status, city);

-- ----------------------------------------------------------------------------
-- 4. blood_compatibility: Component-specific transfusion compatibility matrix
-- ----------------------------------------------------------------------------
CREATE TABLE blood_compatibility (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    component_type ENUM('WHOLE_BLOOD', 'PRBC', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE') NOT NULL,
    donor_blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    recipient_blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    compatibility_level ENUM('EXACT_MATCH', 'COMPATIBLE', 'EMERGENCY_ALTERNATIVE') NOT NULL,
    priority_rank INT NOT NULL COMMENT '1 = preferred exact match, 2 = compatible, 3 = emergency fallback',
    requires_medical_review BOOLEAN NOT NULL DEFAULT TRUE,
    validation_status ENUM('PENDING_VALIDATION', 'VALIDATED', 'DEPRECATED') NOT NULL DEFAULT 'PENDING_VALIDATION',
    validated_by_name VARCHAR(120) NULL,
    validated_by_credential VARCHAR(120) NULL,
    validated_at DATETIME NULL,
    guideline_reference VARCHAR(150) NOT NULL,
    clinical_notes VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_compat_rule UNIQUE (component_type, donor_blood_group, recipient_blood_group),
    CONSTRAINT chk_compat_rank CHECK (priority_rank BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_compat_lookup ON blood_compatibility (component_type, recipient_blood_group, validation_status, priority_rank);

-- ----------------------------------------------------------------------------
-- 5. blood_requests: Emergency and routine component-specific blood requests
-- ----------------------------------------------------------------------------
CREATE TABLE blood_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_code VARCHAR(30) NOT NULL,
    hospital_id BIGINT NOT NULL,
    requested_by_user_id BIGINT NOT NULL,
    blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    component_type ENUM('WHOLE_BLOOD', 'PRBC', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE') NOT NULL,
    units_required INT NOT NULL,
    units_fulfilled INT NOT NULL DEFAULT 0,
    urgency_level ENUM('NORMAL', 'URGENT', 'CRITICAL') NOT NULL DEFAULT 'URGENT',
    search_radius_km INT NOT NULL DEFAULT 10,
    escalation_level INT NOT NULL DEFAULT 0,
    escalated_at DATETIME NULL,
    status ENUM('OPEN', 'MATCHING', 'IN_PROGRESS', 'PARTIALLY_FULFILLED', 'FULFILLED', 'CANCELLED', 'EXPIRED') NOT NULL DEFAULT 'OPEN',
    patient_reference_code VARCHAR(60) NULL COMMENT 'Synthetic anonymized case reference; never store real patient PII',
    clinical_indication VARCHAR(255) NULL,
    required_by DATETIME NOT NULL,
    response_deadline DATETIME NOT NULL,
    fulfilled_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_request_code UNIQUE (request_code),
    CONSTRAINT fk_request_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_request_user FOREIGN KEY (requested_by_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_req_units CHECK (units_required > 0 AND units_fulfilled >= 0 AND units_fulfilled <= units_required),
    CONSTRAINT chk_req_radius CHECK (search_radius_km IN (5, 10, 25, 50, 100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_req_hospital_status ON blood_requests (hospital_id, status, urgency_level);
CREATE INDEX idx_req_bg_comp_status ON blood_requests (blood_group, component_type, status);
CREATE INDEX idx_req_deadline ON blood_requests (status, response_deadline);

-- ----------------------------------------------------------------------------
-- 6. donor_matches: Explainable AI/deterministic donor recommendations & responses
-- ----------------------------------------------------------------------------
CREATE TABLE donor_matches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    donor_id BIGINT NOT NULL,
    compatibility_rule_id BIGINT NULL,
    distance_km DECIMAL(6,2) NOT NULL,
    compatibility_score DECIMAL(5,2) NOT NULL,
    availability_score DECIMAL(5,2) NOT NULL,
    distance_score DECIMAL(5,2) NOT NULL,
    reliability_score DECIMAL(5,2) NOT NULL,
    total_match_score DECIMAL(5,2) NOT NULL,
    explanation_json JSON NOT NULL COMMENT 'Transparent factor breakdown and medical screening disclaimer',
    match_status ENUM('RECOMMENDED', 'NOTIFIED', 'ACCEPTED', 'REJECTED', 'COMPLETED', 'EXPIRED', 'CANCELLED') NOT NULL DEFAULT 'RECOMMENDED',
    contact_disclosed BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'True only after donor accepts or consents to share contact with hospital',
    donor_response_note VARCHAR(255) NULL,
    notified_at DATETIME NULL,
    responded_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_match_req_donor UNIQUE (request_id, donor_id),
    CONSTRAINT fk_match_request FOREIGN KEY (request_id) REFERENCES blood_requests (id) ON DELETE CASCADE,
    CONSTRAINT fk_match_donor FOREIGN KEY (donor_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_match_compat_rule FOREIGN KEY (compatibility_rule_id) REFERENCES blood_compatibility (id) ON DELETE SET NULL,
    CONSTRAINT chk_match_scores CHECK (total_match_score >= 0 AND total_match_score <= 100 AND distance_km >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_match_req_score ON donor_matches (request_id, total_match_score DESC);
CREATE INDEX idx_match_donor_status ON donor_matches (donor_id, match_status);

-- ----------------------------------------------------------------------------
-- 7. campaigns: Blood donation camps & drives
-- ----------------------------------------------------------------------------
CREATE TABLE campaigns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campaign_code VARCHAR(30) NOT NULL,
    organizer_hospital_id BIGINT NULL,
    created_by_user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    venue_name VARCHAR(180) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    start_datetime DATETIME NOT NULL,
    end_datetime DATETIME NOT NULL,
    target_units INT NOT NULL DEFAULT 50,
    registered_count INT NOT NULL DEFAULT 0,
    collected_units INT NOT NULL DEFAULT 0,
    status ENUM('UPCOMING', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'UPCOMING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_campaign_code UNIQUE (campaign_code),
    CONSTRAINT fk_campaign_hospital FOREIGN KEY (organizer_hospital_id) REFERENCES hospital_profiles (id) ON DELETE SET NULL,
    CONSTRAINT fk_campaign_creator FOREIGN KEY (created_by_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_campaign_dates CHECK (end_datetime > start_datetime),
    CONSTRAINT chk_campaign_counts CHECK (target_units > 0 AND registered_count >= 0 AND collected_units >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_campaign_city_status ON campaigns (city, status, start_datetime);

-- ----------------------------------------------------------------------------
-- 8. campaign_registrations: Donor sign-ups for blood donation campaigns
-- ----------------------------------------------------------------------------
CREATE TABLE campaign_registrations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campaign_id BIGINT NOT NULL,
    donor_id BIGINT NOT NULL,
    preferred_slot VARCHAR(30) NULL,
    registration_status ENUM('REGISTERED', 'CHECKED_IN', 'DONATED', 'CANCELLED') NOT NULL DEFAULT 'REGISTERED',
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checked_in_at DATETIME NULL,
    CONSTRAINT uk_camp_reg_unique UNIQUE (campaign_id, donor_id),
    CONSTRAINT fk_camp_reg_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns (id) ON DELETE CASCADE,
    CONSTRAINT fk_camp_reg_donor FOREIGN KEY (donor_id) REFERENCES donor_profiles (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. donor_appointments: Scheduled donation slots with DB-level duplicate guard
-- ----------------------------------------------------------------------------
CREATE TABLE donor_appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_code VARCHAR(30) NOT NULL,
    donor_id BIGINT NOT NULL,
    hospital_id BIGINT NOT NULL,
    request_id BIGINT NULL,
    campaign_id BIGINT NULL,
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL COMMENT 'e.g., 09:00-10:00',
    component_type ENUM('WHOLE_BLOOD', 'PRBC', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE') NOT NULL DEFAULT 'WHOLE_BLOOD',
    status ENUM('SCHEDULED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW') NOT NULL DEFAULT 'SCHEDULED',
    active_booking_key VARCHAR(80) GENERATED ALWAYS AS (
        IF(status IN ('SCHEDULED', 'CONFIRMED'), CONCAT(donor_id, ':', appointment_date), NULL)
    ) VIRTUAL COMMENT 'Prevents duplicate active appointments for the same donor on the same date',
    notes VARCHAR(255) NULL,
    cancelled_reason VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_appointment_code UNIQUE (appointment_code),
    CONSTRAINT uk_donor_active_appointment_day UNIQUE (active_booking_key),
    CONSTRAINT fk_appt_donor FOREIGN KEY (donor_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_appt_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_appt_request FOREIGN KEY (request_id) REFERENCES blood_requests (id) ON DELETE SET NULL,
    CONSTRAINT fk_appt_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_appt_hospital_date ON donor_appointments (hospital_id, appointment_date, status);
CREATE INDEX idx_appt_donor_status ON donor_appointments (donor_id, status, appointment_date);

-- ----------------------------------------------------------------------------
-- 10. donations: Verified completed donation records
-- ----------------------------------------------------------------------------
CREATE TABLE donations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donation_code VARCHAR(30) NOT NULL,
    donor_id BIGINT NOT NULL,
    hospital_id BIGINT NOT NULL,
    request_id BIGINT NULL,
    appointment_id BIGINT NULL,
    campaign_id BIGINT NULL,
    blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    component_type ENUM('WHOLE_BLOOD', 'PRBC', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE') NOT NULL DEFAULT 'WHOLE_BLOOD',
    units_donated INT NOT NULL DEFAULT 1,
    volume_ml INT NOT NULL DEFAULT 350,
    donation_date DATE NOT NULL,
    hemoglobin_g_dl DECIMAL(4,2) NULL,
    screening_cleared_by VARCHAR(120) NOT NULL COMMENT 'Qualified medical officer who cleared donor at collection center',
    status ENUM('RECORDED', 'TESTING_QUARANTINE', 'CLEARED', 'DISCARDED') NOT NULL DEFAULT 'TESTING_QUARANTINE',
    remarks VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_donation_code UNIQUE (donation_code),
    CONSTRAINT fk_donation_donor FOREIGN KEY (donor_id) REFERENCES donor_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_donation_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_donation_request FOREIGN KEY (request_id) REFERENCES blood_requests (id) ON DELETE SET NULL,
    CONSTRAINT fk_donation_appt FOREIGN KEY (appointment_id) REFERENCES donor_appointments (id) ON DELETE SET NULL,
    CONSTRAINT fk_donation_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns (id) ON DELETE SET NULL,
    CONSTRAINT chk_donation_units CHECK (units_donated > 0 AND volume_ml BETWEEN 100 AND 600)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_donations_donor_date ON donations (donor_id, donation_date DESC);
CREATE INDEX idx_donations_hospital_date ON donations (hospital_id, donation_date DESC);

-- ----------------------------------------------------------------------------
-- 11. blood_inventory: Component-specific batch, expiry & quarantine tracking
-- ----------------------------------------------------------------------------
CREATE TABLE blood_inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hospital_id BIGINT NOT NULL,
    source_donation_id BIGINT NULL,
    batch_number VARCHAR(60) NOT NULL,
    bag_code VARCHAR(60) NOT NULL,
    blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    component_type ENUM('WHOLE_BLOOD', 'PRBC', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE') NOT NULL,
    units_initial INT NOT NULL,
    units_available INT NOT NULL,
    volume_ml INT NOT NULL DEFAULT 350,
    collection_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    storage_temperature_c DECIMAL(4,1) NULL,
    storage_unit_code VARCHAR(50) NULL,
    status ENUM('QUARANTINE', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED') NOT NULL DEFAULT 'QUARANTINE',
    testing_status ENUM('PENDING', 'PASSED', 'REACTIVE_HOLD') NOT NULL DEFAULT 'PENDING',
    quarantine_reason VARCHAR(255) NULL,
    released_by VARCHAR(120) NULL,
    released_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_inv_bag_code UNIQUE (bag_code),
    CONSTRAINT uk_inv_hospital_batch_comp UNIQUE (hospital_id, batch_number, component_type),
    CONSTRAINT fk_inv_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_inv_donation FOREIGN KEY (source_donation_id) REFERENCES donations (id) ON DELETE SET NULL,
    CONSTRAINT chk_inv_units CHECK (units_initial > 0 AND units_available >= 0 AND units_available <= units_initial),
    CONSTRAINT chk_inv_dates CHECK (expiry_date >= collection_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_inv_search ON blood_inventory (hospital_id, blood_group, component_type, status, expiry_date);
CREATE INDEX idx_inv_expiry ON blood_inventory (status, expiry_date);

-- ----------------------------------------------------------------------------
-- 12. stock_movements: Immutable ledger of inventory changes (for audit & ML)
-- ----------------------------------------------------------------------------
CREATE TABLE stock_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id BIGINT NOT NULL,
    hospital_id BIGINT NOT NULL,
    request_id BIGINT NULL,
    performed_by_user_id BIGINT NULL,
    movement_type ENUM('STOCK_IN', 'QUARANTINE_HOLD', 'QUARANTINE_RELEASE', 'RESERVE', 'UNRESERVE', 'ISSUE_OUT', 'EXPIRED_WRITE_OFF', 'DISCARD') NOT NULL,
    units_changed INT NOT NULL,
    balance_after INT NOT NULL,
    reason VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_move_inv FOREIGN KEY (inventory_id) REFERENCES blood_inventory (id) ON DELETE CASCADE,
    CONSTRAINT fk_move_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_move_request FOREIGN KEY (request_id) REFERENCES blood_requests (id) ON DELETE SET NULL,
    CONSTRAINT fk_move_user FOREIGN KEY (performed_by_user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_move_balance CHECK (balance_after >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_move_hospital_time ON stock_movements (hospital_id, created_at DESC);
CREATE INDEX idx_move_type_time ON stock_movements (movement_type, created_at DESC);

-- ----------------------------------------------------------------------------
-- 13. notifications: In-app, WebSocket & Email notification log
-- ----------------------------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    message TEXT NOT NULL,
    notification_type ENUM('EMERGENCY_ALERT', 'MATCH_FOUND', 'MATCH_RESPONSE', 'APPOINTMENT', 'LOW_STOCK', 'EXPIRY_ALERT', 'HOSPITAL_VERIFICATION', 'CAMPAIGN', 'REWARD', 'SYSTEM') NOT NULL,
    channel ENUM('IN_APP', 'WEBSOCKET', 'EMAIL', 'MULTI') NOT NULL DEFAULT 'MULTI',
    reference_type VARCHAR(50) NULL,
    reference_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at DATETIME NULL,
    email_sent BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notif_user_unread ON notifications (user_id, is_read, created_at DESC);

-- ----------------------------------------------------------------------------
-- 14. emergency_alerts: Radius escalation & broadcast tracking for emergencies
-- ----------------------------------------------------------------------------
CREATE TABLE emergency_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    escalation_tier INT NOT NULL DEFAULT 1,
    radius_km INT NOT NULL,
    alert_title VARCHAR(180) NOT NULL,
    alert_message TEXT NOT NULL,
    targeted_donor_count INT NOT NULL DEFAULT 0,
    accepted_count INT NOT NULL DEFAULT 0,
    status ENUM('ACTIVE', 'ESCALATED', 'RESOLVED', 'EXPIRED') NOT NULL DEFAULT 'ACTIVE',
    triggered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME NOT NULL,
    resolved_at DATETIME NULL,
    CONSTRAINT fk_alert_request FOREIGN KEY (request_id) REFERENCES blood_requests (id) ON DELETE CASCADE,
    CONSTRAINT chk_alert_counts CHECK (targeted_donor_count >= 0 AND accepted_count >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_alert_req_status ON emergency_alerts (request_id, status);

-- ----------------------------------------------------------------------------
-- 15. donor_rewards: Gamified donor points, tiers and badges
-- ----------------------------------------------------------------------------
CREATE TABLE donor_rewards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_id BIGINT NOT NULL,
    total_points INT NOT NULL DEFAULT 0,
    lifetime_points INT NOT NULL DEFAULT 0,
    current_tier ENUM('BRONZE', 'SILVER', 'GOLD', 'PLATINUM', 'LIFESAVER_ELITE') NOT NULL DEFAULT 'BRONZE',
    badges_json JSON NOT NULL,
    streak_count INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_reward_donor UNIQUE (donor_id),
    CONSTRAINT fk_reward_donor FOREIGN KEY (donor_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_reward_points CHECK (total_points >= 0 AND lifetime_points >= 0 AND streak_count >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 16. reward_transactions: Audit trail of points earned or redeemed
-- ----------------------------------------------------------------------------
CREATE TABLE reward_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_reward_id BIGINT NOT NULL,
    donation_id BIGINT NULL,
    campaign_id BIGINT NULL,
    transaction_type ENUM('EARNED_DONATION', 'EARNED_EMERGENCY', 'EARNED_CAMPAIGN', 'BONUS_BADGE', 'REDEEMED', 'ADJUSTMENT') NOT NULL,
    points_delta INT NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rtx_reward FOREIGN KEY (donor_reward_id) REFERENCES donor_rewards (id) ON DELETE CASCADE,
    CONSTRAINT fk_rtx_donation FOREIGN KEY (donation_id) REFERENCES donations (id) ON DELETE SET NULL,
    CONSTRAINT fk_rtx_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_rtx_reward_date ON reward_transactions (donor_reward_id, created_at DESC);

-- ----------------------------------------------------------------------------
-- 17. certificates: Verifiable digital blood donation certificates with QR hash
-- ----------------------------------------------------------------------------
CREATE TABLE certificates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_number VARCHAR(50) NOT NULL,
    donation_id BIGINT NOT NULL,
    donor_id BIGINT NOT NULL,
    hospital_id BIGINT NOT NULL,
    verification_hash VARCHAR(128) NOT NULL COMMENT 'SHA-256 verification digest embedded in QR code',
    issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    issued_by VARCHAR(120) NOT NULL,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_reason VARCHAR(255) NULL,
    CONSTRAINT uk_cert_number UNIQUE (certificate_number),
    CONSTRAINT uk_cert_donation UNIQUE (donation_id),
    CONSTRAINT uk_cert_hash UNIQUE (verification_hash),
    CONSTRAINT fk_cert_donation FOREIGN KEY (donation_id) REFERENCES donations (id) ON DELETE CASCADE,
    CONSTRAINT fk_cert_donor FOREIGN KEY (donor_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_cert_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 18. chatbot_conversations: User AI assistant sessions
-- ----------------------------------------------------------------------------
CREATE TABLE chatbot_conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_uuid VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    language ENUM('en', 'hi', 'mr') NOT NULL DEFAULT 'en',
    topic VARCHAR(100) NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_message_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_chat_uuid UNIQUE (conversation_uuid),
    CONSTRAINT fk_chat_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_chat_user_time ON chatbot_conversations (user_id, last_message_at DESC);

-- ----------------------------------------------------------------------------
-- 19. chatbot_messages: Grounded KB/LLM conversation messages
-- ----------------------------------------------------------------------------
CREATE TABLE chatbot_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_type ENUM('USER', 'BOT') NOT NULL,
    message_text TEXT NOT NULL,
    source_mode ENUM('VERIFIED_KB', 'LLM_GROUNDED', 'FALLBACK_SAFE') NULL,
    kb_article_code VARCHAR(50) NULL,
    confidence_score DECIMAL(4,3) NULL,
    disclaimer_shown BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_msg_conv FOREIGN KEY (conversation_id) REFERENCES chatbot_conversations (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_chat_msg_conv ON chatbot_messages (conversation_id, created_at ASC);

-- ----------------------------------------------------------------------------
-- 20. stock_predictions: Demand forecasting with confidence & limitations
-- ----------------------------------------------------------------------------
CREATE TABLE stock_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hospital_id BIGINT NULL COMMENT 'NULL indicates network-wide aggregated forecast',
    blood_group ENUM('A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG') NOT NULL,
    component_type ENUM('WHOLE_BLOOD', 'PRBC', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE') NOT NULL,
    forecast_date DATE NOT NULL,
    forecast_horizon_days INT NOT NULL,
    predicted_demand_units DECIMAL(8,2) NOT NULL,
    predicted_lower_bound DECIMAL(8,2) NOT NULL,
    predicted_upper_bound DECIMAL(8,2) NOT NULL,
    confidence_score DECIMAL(4,3) NOT NULL,
    model_version VARCHAR(50) NOT NULL,
    methodology_note VARCHAR(255) NOT NULL,
    limitations_note VARCHAR(255) NOT NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pred_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_pred_values CHECK (
        forecast_horizon_days > 0 AND
        predicted_lower_bound >= 0 AND
        predicted_demand_units >= predicted_lower_bound AND
        predicted_upper_bound >= predicted_demand_units AND
        confidence_score >= 0.000 AND confidence_score <= 1.000
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_pred_lookup ON stock_predictions (hospital_id, component_type, blood_group, forecast_date);

-- ----------------------------------------------------------------------------
-- 21. audit_logs: Security, compliance & operational audit trail
-- ----------------------------------------------------------------------------
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT NULL,
    actor_role VARCHAR(30) NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id BIGINT NULL,
    details_json JSON NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    severity ENUM('INFO', 'WARN', 'SECURITY_ALERT') NOT NULL DEFAULT 'INFO',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_entity ON audit_logs (entity_type, entity_id, created_at DESC);
CREATE INDEX idx_audit_severity_time ON audit_logs (severity, created_at DESC);

-- ----------------------------------------------------------------------------
-- 22. login_history: Authentication telemetry & suspicious activity detection
-- ----------------------------------------------------------------------------
CREATE TABLE login_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    attempted_email VARCHAR(150) NOT NULL,
    login_status ENUM('SUCCESS', 'FAILED_BAD_CREDENTIALS', 'FAILED_LOCKED', 'FAILED_INACTIVE') NOT NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    suspicious_flag BOOLEAN NOT NULL DEFAULT FALSE,
    suspicious_reason VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_login_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_login_email_time ON login_history (attempted_email, created_at DESC);
CREATE INDEX idx_login_suspicious ON login_history (suspicious_flag, created_at DESC);
