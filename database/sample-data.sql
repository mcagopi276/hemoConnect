-- ============================================================================
-- HemoConnect - Synthetic Sample Dataset (All 22 Tables)
-- ============================================================================
-- PREREQUISITE:
-- 1. Run `database/schema.sql` (or Flyway V1)
-- 2. Run `database/migrations/V2__seed_validated_blood_compatibility.sql`
-- 3. Run this file (`database/sample-data.sql`)
--
-- PRIVACY & SAFETY NOTICE:
-- All names, emails, phones, registration IDs, patient references, and
-- coordinates in this file are 100% SYNTHETIC demonstration data.
-- Demo user password hashes are initialized/rotated by the Spring Boot
-- `DemoDataInitializer` in `dev` profile using BCryptPasswordEncoder.
-- ============================================================================

USE hemoconnect;

-- 1. users
INSERT INTO users (id, email, password_hash, full_name, phone, role, preferred_language, account_status, email_verified, failed_login_attempts, last_login_at) VALUES
(1,  'admin@hemoconnect.demo',             '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Dr. Kavita Deshpande', '+919800000001', 'ADMIN',    'en', 'ACTIVE',               TRUE, 0, '2026-12-01 09:00:00'),
(2,  'hospital.sahyadri@hemoconnect.demo', '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Dr. Rajeshwar Joshi',  '+919800000002', 'HOSPITAL', 'en', 'ACTIVE',               TRUE, 0, '2026-12-02 08:30:00'),
(3,  'hospital.careplus@hemoconnect.demo', '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Dr. Sunita Gokhale',   '+919800000003', 'HOSPITAL', 'mr', 'ACTIVE',               TRUE, 0, '2026-12-02 07:45:00'),
(4,  'hospital.pending@hemoconnect.demo',  '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Mr. Manoj Sawant',     '+919800000004', 'HOSPITAL', 'en', 'PENDING_VERIFICATION', TRUE, 0, NULL),
(5,  'aarav.donor@hemoconnect.demo',       '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Aarav Sharma',         '+919800000005', 'DONOR',    'hi', 'ACTIVE',               TRUE, 0, '2026-12-02 10:15:00'),
(6,  'priya.donor@hemoconnect.demo',       '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Priya Deshmukh',       '+919800000006', 'DONOR',    'mr', 'ACTIVE',               TRUE, 0, '2026-12-02 11:00:00'),
(7,  'rohan.donor@hemoconnect.demo',       '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Rohan Patil',          '+919800000007', 'DONOR',    'en', 'ACTIVE',               TRUE, 0, '2026-12-01 18:20:00'),
(8,  'sneha.donor@hemoconnect.demo',       '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Sneha Joshi',          '+919800000008', 'DONOR',    'en', 'ACTIVE',               TRUE, 0, '2026-11-30 14:10:00'),
(9,  'vikram.donor@hemoconnect.demo',      '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Vikram Kulkarni',      '+919800000009', 'DONOR',    'mr', 'ACTIVE',               TRUE, 0, '2026-12-01 21:00:00'),
(10, 'meera.donor@hemoconnect.demo',       '$2a$10$SYNTHETIC.DEV.INIT.ONLY.HASH00000000000000000000000000', 'Meera Nair',           '+919800000010', 'DONOR',    'en', 'ACTIVE',               TRUE, 0, '2026-11-28 16:00:00');

-- 2. donor_profiles
INSERT INTO donor_profiles (id, user_id, donor_code, blood_group, date_of_birth, gender, weight_kg, address_line, city, state, postal_code, latitude, longitude, approx_latitude, approx_longitude, is_available, emergency_opt_in, last_donation_date, configured_gap_days, next_eligible_date, screening_status, total_donations, qr_token, privacy_hide_exact_location) VALUES
(1, 5,  'HC-DNR-2026-0001', 'O_POS',  '1998-04-12', 'MALE',   71.50, 'Synthetic Lane 4, Shivajinagar', 'Pune', 'Maharashtra', '411005', 18.530820, 73.847460, 18.5300, 73.8500, TRUE,  TRUE,  '2026-07-10', 90, '2026-10-08', 'PROTOTYPE_ELIGIBLE',         4, 'QR-DNR-9F2A1001', TRUE),
(2, 6,  'HC-DNR-2026-0002', 'O_NEG',  '1999-09-21', 'FEMALE', 56.00, 'Synthetic Park, Kothrud',        'Pune', 'Maharashtra', '411038', 18.507350, 73.807650, 18.5100, 73.8100, TRUE,  TRUE,  '2026-06-05', 90, '2026-09-03', 'PROTOTYPE_ELIGIBLE',         3, 'QR-DNR-9F2A1002', TRUE),
(3, 7,  'HC-DNR-2026-0003', 'A_POS',  '1996-11-02', 'MALE',   75.00, 'Synthetic Road, Baner',          'Pune', 'Maharashtra', '411045', 18.559000, 73.786800, 18.5600, 73.7900, TRUE,  TRUE,  '2026-08-01', 90, '2026-10-30', 'PROTOTYPE_ELIGIBLE',         2, 'QR-DNR-9F2A1003', TRUE),
(4, 8,  'HC-DNR-2026-0004', 'B_POS',  '2000-01-19', 'FEMALE', 54.50, 'Synthetic Enclave, Hadapsar',    'Pune', 'Maharashtra', '411028', 18.508900, 73.926000, 18.5100, 73.9300, TRUE,  TRUE,  NULL,         90, NULL,         'PENDING_CLINICAL_SCREENING', 0, 'QR-DNR-9F2A1004', TRUE),
(5, 9,  'HC-DNR-2026-0005', 'AB_POS', '1995-07-08', 'MALE',   79.20, 'Synthetic Square, Viman Nagar',  'Pune', 'Maharashtra', '411014', 18.567900, 73.914300, 18.5700, 73.9100, TRUE,  TRUE,  '2026-10-15', 90, '2027-01-13', 'TEMPORARILY_DEFERRED',       5, 'QR-DNR-9F2A1005', TRUE),
(6, 10, 'HC-DNR-2026-0006', 'A_NEG',  '1997-12-25', 'FEMALE', 58.00, 'Synthetic Sector 7, Nigdi',      'Pune', 'Maharashtra', '411044', 18.649200, 73.770700, 18.6500, 73.7700, FALSE, FALSE, '2026-05-12', 90, '2026-08-10', 'PROTOTYPE_ELIGIBLE',         1, 'QR-DNR-9F2A1006', TRUE);

-- 3. hospital_profiles
INSERT INTO hospital_profiles (id, user_id, hospital_code, hospital_name, registration_number, hospital_type, has_blood_bank, contact_person_name, emergency_phone, address_line, city, state, postal_code, latitude, longitude, verification_status, verified_by_admin_id, verified_at, low_stock_threshold_units) VALUES
(1, 2, 'HC-HSP-2026-001', 'Sahyadri Synthetic Multispecialty Blood Bank', 'MH-BB-SYN-2026-101', 'CHARITABLE', TRUE, 'Dr. Rajeshwar Joshi', '+912025550101', 'Synthetic Medical Campus, Deccan Gymkhana', 'Pune', 'Maharashtra', '411004', 18.516726, 73.841520, 'VERIFIED', 1,    '2026-01-20 11:30:00', 5),
(2, 3, 'HC-HSP-2026-002', 'CarePlus Synthetic Regional Blood Center',    'MH-BB-SYN-2026-102', 'BLOOD_BANK', TRUE, 'Dr. Sunita Gokhale',  '+912025550102', 'Synthetic Health Avenue, Koregaon Park',    'Pune', 'Maharashtra', '411001', 18.536207, 73.893974, 'VERIFIED', 1,    '2026-01-22 15:00:00', 4),
(3, 4, 'HC-HSP-2026-003', 'City Trauma Synthetic Care Hospital',         'MH-BB-SYN-2026-103', 'PRIVATE',    TRUE, 'Mr. Manoj Sawant',    '+912025550103', 'Synthetic Bypass Road, Wakad',              'Pune', 'Maharashtra', '411057', 18.598700, 73.762500, 'PENDING',  NULL, NULL,                  5);

-- 4. blood_requests
INSERT INTO blood_requests (id, request_code, hospital_id, requested_by_user_id, blood_group, component_type, units_required, units_fulfilled, urgency_level, search_radius_km, escalation_level, status, patient_reference_code, clinical_indication, required_by, response_deadline, fulfilled_at) VALUES
(1, 'HC-REQ-2026-0001', 1, 2, 'O_NEG', 'PRBC',      2, 0, 'CRITICAL', 10, 1, 'MATCHING',    'SYN-CASE-8841', 'Post-operative acute anemia (synthetic case)', '2026-12-03 04:00:00', '2026-12-02 23:30:00', NULL),
(2, 'HC-REQ-2026-0002', 2, 3, 'A_POS', 'PLATELETS', 2, 0, 'URGENT',   25, 0, 'IN_PROGRESS', 'SYN-CASE-8842', 'Thrombocytopenia support (synthetic case)',   '2026-12-03 14:00:00', '2026-12-03 06:00:00', NULL),
(3, 'HC-REQ-2026-0003', 1, 2, 'B_POS', 'PLASMA',    3, 3, 'NORMAL',   10, 0, 'FULFILLED',   'SYN-CASE-8830', 'Coagulation factor replacement (synthetic)',  '2026-11-28 18:00:00', '2026-11-28 12:00:00', '2026-11-28 11:15:00');

-- 5. donor_matches
INSERT INTO donor_matches (id, request_id, donor_id, compatibility_rule_id, distance_km, compatibility_score, availability_score, distance_score, reliability_score, total_match_score, explanation_json, match_status, contact_disclosed, donor_response_note, notified_at, responded_at) VALUES
(1, 1, 2, (SELECT id FROM blood_compatibility WHERE component_type='PRBC' AND donor_blood_group='O_NEG' AND recipient_blood_group='O_NEG' LIMIT 1), 3.72, 100.00, 100.00, 92.56, 90.00, 96.39,
 JSON_OBJECT('component','PRBC','compatibilityLevel','EXACT_MATCH','distanceKm',3.72,'gapDaysConfigured',90,'daysSinceLastDonation',180,'weights',JSON_OBJECT('compatibility',0.40,'distance',0.30,'availability',0.20,'reliability',0.10),'disclaimer','Prototype pre-screening match only; final medical clearance required by blood bank.'),
 'ACCEPTED', TRUE, 'Available to reach Deccan center within 35 mins', '2026-12-02 21:05:00', '2026-12-02 21:12:00'),
(2, 2, 3, (SELECT id FROM blood_compatibility WHERE component_type='PLATELETS' AND donor_blood_group='A_POS' AND recipient_blood_group='A_POS' LIMIT 1), 11.58, 100.00, 100.00, 76.84, 85.00, 91.55,
 JSON_OBJECT('component','PLATELETS','compatibilityLevel','EXACT_MATCH','distanceKm',11.58,'gapDaysConfigured',90,'daysSinceLastDonation',123,'weights',JSON_OBJECT('compatibility',0.40,'distance',0.30,'availability',0.20,'reliability',0.10),'disclaimer','Prototype pre-screening match only; final medical clearance required by blood bank.'),
 'NOTIFIED', FALSE, NULL, '2026-12-02 20:40:00', NULL);

-- 6. campaigns
INSERT INTO campaigns (id, campaign_code, organizer_hospital_id, created_by_user_id, title, description, venue_name, address_line, city, state, latitude, longitude, start_datetime, end_datetime, target_units, registered_count, collected_units, status) VALUES
(1, 'HC-CMP-2026-001', 1, 2, 'Pune Youth Winter Blood Donation Drive', 'Community voluntary blood donation camp with medical screening and digital certificates.', 'Deccan Community Hall (Synthetic)', 'FC Road, Deccan Gymkhana', 'Pune', 'Maharashtra', 18.519600, 73.841900, '2026-11-25 09:00:00', '2026-12-05 17:00:00', 80, 2, 1, 'ACTIVE'),
(2, 'HC-CMP-2026-002', 2, 3, 'Koregaon Park Platelet Awareness Camp', 'Apheresis platelet awareness and voluntary donor registration camp.', 'KP Wellness Auditorium (Synthetic)', 'Lane 6, Koregaon Park', 'Pune', 'Maharashtra', 18.536900, 73.896200, '2026-12-15 09:00:00', '2026-12-15 17:00:00', 60, 1, 0, 'UPCOMING');

-- 7. campaign_registrations
INSERT INTO campaign_registrations (id, campaign_id, donor_id, preferred_slot, registration_status, checked_in_at) VALUES
(1, 1, 1, '10:00-11:00', 'DONATED',    '2026-11-26 10:05:00'),
(2, 1, 3, '11:00-12:00', 'REGISTERED', NULL),
(3, 2, 4, '09:30-10:30', 'REGISTERED', NULL);

-- 8. donor_appointments
INSERT INTO donor_appointments (id, appointment_code, donor_id, hospital_id, request_id, campaign_id, appointment_date, time_slot, component_type, status, notes) VALUES
(1, 'HC-APT-2026-0001', 1, 1, NULL, 1,    '2026-07-10', '10:00-11:00', 'WHOLE_BLOOD', 'COMPLETED', 'Completed voluntary drive donation'),
(2, 'HC-APT-2026-0002', 2, 1, 1,    NULL, '2026-12-03', '09:00-10:00', 'PRBC',        'CONFIRMED', 'Emergency O- PRBC response'),
(3, 'HC-APT-2026-0003', 4, 2, NULL, 2,    '2026-12-15', '09:30-10:30', 'PLATELETS',   'SCHEDULED', 'First-time platelet screening & donation');

-- 9. donations
INSERT INTO donations (id, donation_code, donor_id, hospital_id, request_id, appointment_id, campaign_id, blood_group, component_type, units_donated, volume_ml, donation_date, hemoglobin_g_dl, screening_cleared_by, status, remarks) VALUES
(1, 'HC-DON-2026-0001', 1, 1, NULL, 1,    1,    'O_POS',  'PRBC',   1, 350, '2026-07-10', 14.20, 'Dr. R. Joshi (MO-SYN-112)',  'CLEARED',            'All TTI screening tests non-reactive'),
(2, 'HC-DON-2026-0002', 3, 2, NULL, NULL, NULL, 'A_POS',  'PRBC',   1, 450, '2026-08-01', 14.80, 'Dr. S. Gokhale (MO-SYN-204)','CLEARED',            'All TTI screening tests non-reactive'),
(3, 'HC-DON-2026-0003', 5, 2, NULL, NULL, NULL, 'AB_POS', 'PLASMA', 1, 300, '2026-10-15', 13.90, 'Dr. S. Gokhale (MO-SYN-204)','TESTING_QUARANTINE', 'Awaiting NAT confirmation');

-- 10. blood_inventory
INSERT INTO blood_inventory (id, hospital_id, source_donation_id, batch_number, bag_code, blood_group, component_type, units_initial, units_available, volume_ml, collection_date, expiry_date, storage_temperature_c, storage_unit_code, status, testing_status, quarantine_reason, released_by, released_at) VALUES
(1, 1, 1,    'BCH-SYH-2026-101', 'BAG-SYH-00101', 'O_POS',  'PRBC',      4, 4, 350, '2026-11-15', '2026-12-27', 4.0,   'REF-A1', 'AVAILABLE',  'PASSED',  NULL,                           'Dr. R. Joshi', '2026-11-16 14:00:00'),
(2, 1, NULL, 'BCH-SYH-2026-102', 'BAG-SYH-00102', 'O_NEG',  'PRBC',      2, 1, 350, '2026-11-20', '2027-01-01', 4.1,   'REF-A2', 'AVAILABLE',  'PASSED',  NULL,                           'Dr. R. Joshi', '2026-11-21 10:00:00'),
(3, 2, 2,    'BCH-CRP-2026-201', 'BAG-CRP-00201', 'A_POS',  'PRBC',      6, 6, 450, '2026-11-18', '2026-12-30', 3.9,   'REF-B1', 'AVAILABLE',  'PASSED',  NULL,                           'Dr. S. Gokhale', '2026-11-19 11:30:00'),
(4, 2, 3,    'BCH-CRP-2026-202', 'BAG-CRP-00202', 'AB_POS', 'PLASMA',    2, 2, 250, '2026-11-30', '2027-11-30', -25.0, 'FRZ-C1', 'QUARANTINE', 'PENDING', 'Routine post-collection serology & NAT pending', NULL, NULL),
(5, 1, NULL, 'BCH-SYH-2026-103', 'BAG-SYH-00103', 'B_POS',  'PLATELETS', 2, 2, 220, '2026-11-30', '2026-12-05', 22.0,  'PLT-AG1','AVAILABLE',  'PASSED',  NULL,                           'Dr. R. Joshi', '2026-12-01 09:00:00');

-- 11. stock_movements
INSERT INTO stock_movements (id, inventory_id, hospital_id, request_id, performed_by_user_id, movement_type, units_changed, balance_after, reason) VALUES
(1, 1, 1, NULL, 2, 'STOCK_IN',           4, 4, 'Initial cleared PRBC batch'),
(2, 2, 1, NULL, 2, 'STOCK_IN',           2, 2, 'Initial cleared O- PRBC batch'),
(3, 2, 1, 3,    2, 'ISSUE_OUT',         -1, 1, 'Issued 1 unit for trauma support (low stock alert triggered)'),
(4, 4, 2, NULL, 3, 'QUARANTINE_HOLD',    2, 2, 'Placed in quarantine awaiting TTI/NAT clearance'),
(5, 5, 1, NULL, 2, 'STOCK_IN',           2, 2, 'Platelet concentrate added to agitator PLT-AG1');

-- 12. notifications
INSERT INTO notifications (id, user_id, title, message, notification_type, channel, reference_type, reference_id, is_read, email_sent) VALUES
(1, 6, 'Critical O- PRBC Request Nearby (3.7 km)', 'Sahyadri Synthetic Multispecialty Blood Bank needs 2 units of O- PRBC within 10 km.', 'EMERGENCY_ALERT', 'MULTI', 'BLOOD_REQUEST', 1, TRUE,  TRUE),
(2, 2, 'Low Stock Alert: O_NEG PRBC (1 unit left)', 'Available O_NEG PRBC stock fell below configured threshold of 5 units.',           'LOW_STOCK',       'MULTI', 'BLOOD_INVENTORY', 2, FALSE, TRUE),
(3, 2, 'Donor Accepted Emergency Request HC-REQ-2026-0001', 'Donor Priya Deshmukh accepted request HC-REQ-2026-0001. Contact details disclosed.', 'MATCH_RESPONSE', 'WEBSOCKET', 'DONOR_MATCH', 1, FALSE, FALSE);

-- 13. emergency_alerts
INSERT INTO emergency_alerts (id, request_id, escalation_tier, radius_km, alert_title, alert_message, targeted_donor_count, accepted_count, status, triggered_at, expires_at) VALUES
(1, 1, 1, 10, 'CRITICAL O- PRBC Alert - Deccan Pune', 'Urgent 2 units of O- PRBC needed at Sahyadri Synthetic Blood Bank.', 1, 1, 'ACTIVE', '2026-12-02 21:05:00', '2026-12-02 23:30:00');

-- 14. donor_rewards
INSERT INTO donor_rewards (id, donor_id, total_points, lifetime_points, current_tier, badges_json, streak_count) VALUES
(1, 1, 450, 450, 'GOLD',     JSON_ARRAY(JSON_OBJECT('code','FIRST_DROP','name','First Drop','earnedAt','2025-10-10'), JSON_OBJECT('code','CAMPAIGN_HERO','name','Campaign Hero','earnedAt','2026-07-10')), 4),
(2, 2, 380, 380, 'SILVER',   JSON_ARRAY(JSON_OBJECT('code','UNIVERSAL_RBC','name','O- Lifesaver','earnedAt','2026-06-05')), 3),
(3, 3, 220, 220, 'SILVER',   JSON_ARRAY(JSON_OBJECT('code','FIRST_DROP','name','First Drop','earnedAt','2026-01-14')), 2),
(4, 4, 0,   0,   'BRONZE',   JSON_ARRAY(), 0),
(5, 5, 620, 620, 'PLATINUM', JSON_ARRAY(JSON_OBJECT('code','FIVE_TIMES_HERO','name','5x Donor Champion','earnedAt','2026-10-15')), 5),
(6, 6, 100, 100, 'BRONZE',   JSON_ARRAY(JSON_OBJECT('code','FIRST_DROP','name','First Drop','earnedAt','2026-05-12')), 1);

-- 15. reward_transactions
INSERT INTO reward_transactions (id, donor_reward_id, donation_id, campaign_id, transaction_type, points_delta, description) VALUES
(1, 1, 1, 1,    'EARNED_DONATION', 100, 'Completed voluntary blood donation HC-DON-2026-0001'),
(2, 1, 1, 1,    'EARNED_CAMPAIGN',  50, 'Campaign drive participation bonus'),
(3, 3, 2, NULL, 'EARNED_DONATION', 100, 'Completed voluntary blood donation HC-DON-2026-0002');

-- 16. certificates
INSERT INTO certificates (id, certificate_number, donation_id, donor_id, hospital_id, verification_hash, issued_at, issued_by, is_revoked) VALUES
(1, 'HC-CERT-2026-0001', 1, 1, 1, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', '2026-07-11 10:00:00', 'Dr. Rajeshwar Joshi', FALSE),
(2, 'HC-CERT-2026-0002', 2, 3, 2, '8f434346648f6b96df89dda901c5176b10a6d83961dd3c1ac88b59b2dc327aa4', '2026-08-02 12:00:00', 'Dr. Sunita Gokhale',  FALSE);

-- 17. chatbot_conversations
INSERT INTO chatbot_conversations (id, conversation_uuid, user_id, language, topic) VALUES
(1, 'conv-demo-0001-en', 5, 'en', 'Eligibility & Donation Process');

-- 18. chatbot_messages
INSERT INTO chatbot_messages (id, conversation_id, sender_type, message_text, source_mode, kb_article_code, confidence_score, disclaimer_shown) VALUES
(1, 1, 'USER', 'How many days should I wait between two blood donations?', NULL, NULL, NULL, FALSE),
(2, 1, 'BOT',  'In HemoConnect prototype screening, a 90-day (3-month) gap is used as an initial scheduling filter for whole blood donations. Final donor eligibility is always determined on-site by a qualified blood-bank medical officer after hemoglobin and health screening.', 'VERIFIED_KB', 'KB-ELIG-002', 0.960, TRUE);

-- 19. stock_predictions
INSERT INTO stock_predictions (id, hospital_id, blood_group, component_type, forecast_date, forecast_horizon_days, predicted_demand_units, predicted_lower_bound, predicted_upper_bound, confidence_score, model_version, methodology_note, limitations_note) VALUES
(1, 1, 'O_NEG', 'PRBC',      '2026-12-09', 7, 4.50, 2.00, 7.00, 0.740, 'moving-avg-seasonal-v1.0', '7-day moving average with day-of-week & urgency weighting over stock_movements', 'Prototype baseline forecast; does not model sudden mass-casualty spikes or external hospital diversions.'),
(2, 1, 'B_POS', 'PLATELETS', '2026-12-09', 7, 3.20, 1.50, 5.00, 0.710, 'moving-avg-seasonal-v1.0', '7-day moving average over platelet issue_out movements',                          'Short 5-day platelet shelf life increases variance; verify with clinical hematology schedule.');

-- 20. audit_logs
INSERT INTO audit_logs (id, actor_user_id, actor_role, action, entity_type, entity_id, details_json, ip_address, severity) VALUES
(1, 1, 'ADMIN',    'HOSPITAL_VERIFIED',       'HOSPITAL_PROFILE', 1, JSON_OBJECT('hospitalCode','HC-HSP-2026-001','status','VERIFIED'), '127.0.0.1', 'INFO'),
(2, 2, 'HOSPITAL', 'EMERGENCY_REQUEST_RAISED','BLOOD_REQUEST',    1, JSON_OBJECT('requestCode','HC-REQ-2026-0001','urgency','CRITICAL'), '127.0.0.1', 'INFO');

-- 21. login_history
INSERT INTO login_history (id, user_id, attempted_email, login_status, ip_address, user_agent, suspicious_flag, suspicious_reason) VALUES
(1, 1,    'admin@hemoconnect.demo',          'SUCCESS',                '127.0.0.1', 'Mozilla/5.0 DemoClient', FALSE, NULL),
(2, NULL, 'unknown.attacker@example.invalid', 'FAILED_BAD_CREDENTIALS', '198.51.100.42', 'curl/8.0',         TRUE,  'Multiple rapid failed attempts from unrecognized IP');
