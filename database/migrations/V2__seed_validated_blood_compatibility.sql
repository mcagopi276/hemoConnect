-- ============================================================================
-- Flyway Migration V2: Component-Specific Blood Compatibility Matrix
-- ============================================================================
-- IMPORTANT CLINICAL GOVERNANCE NOTICE:
-- Compatibility rules are separated by blood component (PRBC, WHOLE_BLOOD,
-- PLASMA, PLATELETS, CRYOPRECIPITATE). Do NOT collapse these into a single
-- universal compatibility table.
-- Before clinical use in any real hospital, a qualified Transfusion Medicine /
-- Blood Bank Medical Officer MUST review, verify, and digitally approve every
-- rule in this table (`validation_status`, `validated_by_name`, `validated_at`).
-- ============================================================================

INSERT INTO blood_compatibility (
    component_type,
    donor_blood_group,
    recipient_blood_group,
    compatibility_level,
    priority_rank,
    requires_medical_review,
    validation_status,
    validated_by_name,
    validated_by_credential,
    validated_at,
    guideline_reference,
    clinical_notes
) VALUES
-- ----------------------------------------------------------------------------
-- 1. PRBC (Packed Red Blood Cells) - RBC Antigen / Recipient Antibody Rules
-- ----------------------------------------------------------------------------
('PRBC', 'O_NEG', 'O_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for O- PRBC'),
('PRBC', 'O_NEG', 'O_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC compatible for O+ recipient'),
('PRBC', 'O_NEG', 'A_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC compatible for A- recipient'),
('PRBC', 'O_NEG', 'A_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC compatible for A+ recipient'),
('PRBC', 'O_NEG', 'B_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC compatible for B- recipient'),
('PRBC', 'O_NEG', 'B_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC compatible for B+ recipient'),
('PRBC', 'O_NEG', 'AB_NEG', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC compatible for AB- recipient'),
('PRBC', 'O_NEG', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O- PRBC universal RBC donor for AB+ recipient'),

('PRBC', 'O_POS', 'O_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for O+ PRBC'),
('PRBC', 'O_POS', 'A_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O+ PRBC compatible for Rh+ A recipient'),
('PRBC', 'O_POS', 'B_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O+ PRBC compatible for Rh+ B recipient'),
('PRBC', 'O_POS', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'O+ PRBC compatible for Rh+ AB recipient'),

('PRBC', 'A_NEG', 'A_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for A- PRBC'),
('PRBC', 'A_NEG', 'A_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'A- PRBC compatible for A+ recipient'),
('PRBC', 'A_NEG', 'AB_NEG', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'A- PRBC compatible for AB- recipient'),
('PRBC', 'A_NEG', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'A- PRBC compatible for AB+ recipient'),

('PRBC', 'A_POS', 'A_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for A+ PRBC'),
('PRBC', 'A_POS', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'A+ PRBC compatible for AB+ recipient'),

('PRBC', 'B_NEG', 'B_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for B- PRBC'),
('PRBC', 'B_NEG', 'B_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'B- PRBC compatible for B+ recipient'),
('PRBC', 'B_NEG', 'AB_NEG', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'B- PRBC compatible for AB- recipient'),
('PRBC', 'B_NEG', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'B- PRBC compatible for AB+ recipient'),

('PRBC', 'B_POS', 'B_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for B+ PRBC'),
('PRBC', 'B_POS', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'B+ PRBC compatible for AB+ recipient'),

('PRBC', 'AB_NEG', 'AB_NEG', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for AB- PRBC'),
('PRBC', 'AB_NEG', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'AB- PRBC compatible for AB+ recipient'),

('PRBC', 'AB_POS', 'AB_POS', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS India & AABB Red Cell Guidelines', 'Exact ABO/RhD match for AB+ PRBC'),

-- ----------------------------------------------------------------------------
-- 2. WHOLE_BLOOD - Strictly ABO-identical preferred (contains donor plasma)
-- ----------------------------------------------------------------------------
('WHOLE_BLOOD', 'O_NEG',  'O_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'O_POS',  'O_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'A_NEG',  'A_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'A_POS',  'A_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'B_NEG',  'B_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'B_POS',  'B_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'AB_NEG', 'AB_NEG', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'AB_POS', 'AB_POS', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO/RhD identical whole blood'),
('WHOLE_BLOOD', 'O_NEG',  'O_POS',  'EMERGENCY_ALTERNATIVE', 3, TRUE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'AABB Massive Hemorrhage Low-Titer O Protocol', 'Emergency low-titer O- whole blood requires blood-bank officer review'),
('WHOLE_BLOOD', 'A_NEG',  'A_POS',  'COMPATIBLE',  2, TRUE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO-identical Rh- whole blood for Rh+ recipient; verify crossmatch'),
('WHOLE_BLOOD', 'B_NEG',  'B_POS',  'COMPATIBLE',  2, TRUE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO-identical Rh- whole blood for Rh+ recipient; verify crossmatch'),
('WHOLE_BLOOD', 'AB_NEG', 'AB_POS', 'COMPATIBLE',  2, TRUE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS Whole Blood Protocol', 'ABO-identical Rh- whole blood for Rh+ recipient; verify crossmatch'),

-- ----------------------------------------------------------------------------
-- 3. PLASMA (FFP) - Reverse ABO Rule (AB = Universal Plasma Donor)
-- ----------------------------------------------------------------------------
('PLASMA', 'AB_POS', 'AB_POS', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact AB+ FFP match (no anti-A/anti-B)'),
('PLASMA', 'AB_POS', 'AB_NEG', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP has no anti-A/B; cell-free plasma compatible across Rh'),
('PLASMA', 'AB_POS', 'A_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP universal plasma compatible with A+'),
('PLASMA', 'AB_POS', 'A_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP universal plasma compatible with A-'),
('PLASMA', 'AB_POS', 'B_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP universal plasma compatible with B+'),
('PLASMA', 'AB_POS', 'B_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP universal plasma compatible with B-'),
('PLASMA', 'AB_POS', 'O_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP universal plasma compatible with O+'),
('PLASMA', 'AB_POS', 'O_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB FFP universal plasma compatible with O-'),

('PLASMA', 'AB_NEG', 'AB_NEG', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact AB- FFP match'),
('PLASMA', 'AB_NEG', 'AB_POS', 'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with AB+'),
('PLASMA', 'AB_NEG', 'A_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with A+'),
('PLASMA', 'AB_NEG', 'A_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with A-'),
('PLASMA', 'AB_NEG', 'B_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with B+'),
('PLASMA', 'AB_NEG', 'B_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with B-'),
('PLASMA', 'AB_NEG', 'O_POS',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with O+'),
('PLASMA', 'AB_NEG', 'O_NEG',  'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'AB- FFP compatible with O-'),

('PLASMA', 'A_POS', 'A_POS',   'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact A+ FFP match'),
('PLASMA', 'A_POS', 'A_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group A FFP compatible with A-'),
('PLASMA', 'A_POS', 'O_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group A FFP (anti-B only) compatible with Group O'),
('PLASMA', 'A_POS', 'O_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group A FFP (anti-B only) compatible with Group O-'),

('PLASMA', 'A_NEG', 'A_NEG',   'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact A- FFP match'),
('PLASMA', 'A_NEG', 'A_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group A- FFP compatible with A+'),
('PLASMA', 'A_NEG', 'O_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group A- FFP compatible with O+'),
('PLASMA', 'A_NEG', 'O_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group A- FFP compatible with O-'),

('PLASMA', 'B_POS', 'B_POS',   'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact B+ FFP match'),
('PLASMA', 'B_POS', 'B_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group B+ FFP compatible with B-'),
('PLASMA', 'B_POS', 'O_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group B+ FFP (anti-A only) compatible with Group O+'),
('PLASMA', 'B_POS', 'O_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group B+ FFP (anti-A only) compatible with Group O-'),

('PLASMA', 'B_NEG', 'B_NEG',   'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact B- FFP match'),
('PLASMA', 'B_NEG', 'B_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group B- FFP compatible with B+'),
('PLASMA', 'B_NEG', 'O_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group B- FFP compatible with O+'),
('PLASMA', 'B_NEG', 'O_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Group B- FFP compatible with O-'),

('PLASMA', 'O_POS', 'O_POS',   'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact O+ FFP match'),
('PLASMA', 'O_POS', 'O_NEG',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'O+ FFP compatible with O- recipient'),
('PLASMA', 'O_NEG', 'O_NEG',   'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'Exact O- FFP match'),
('PLASMA', 'O_NEG', 'O_POS',   'COMPATIBLE',  2, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/DGHS FFP Compatibility Guidelines', 'O- FFP compatible with O+ recipient'),

-- ----------------------------------------------------------------------------
-- 4. PLATELETS - ABO-identical preferred; plasma-compatible secondary w/ Rh caution
-- ----------------------------------------------------------------------------
('PLATELETS', 'O_NEG',  'O_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'O_NEG',  'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'O- platelets compatible for O+'),
('PLATELETS', 'O_POS',  'O_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'A_NEG',  'A_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'A_NEG',  'A_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'A- platelets compatible for A+'),
('PLATELETS', 'A_NEG',  'O_NEG',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible A- platelets for O- (review anti-B/donor titer)'),
('PLATELETS', 'A_NEG',  'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible A- platelets for O+'),
('PLATELETS', 'A_POS',  'A_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'A_POS',  'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible A+ platelets for O+'),
('PLATELETS', 'B_NEG',  'B_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'B_NEG',  'B_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'B- platelets compatible for B+'),
('PLATELETS', 'B_NEG',  'O_NEG',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible B- platelets for O-'),
('PLATELETS', 'B_NEG',  'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible B- platelets for O+'),
('PLATELETS', 'B_POS',  'B_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'B_POS',  'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible B+ platelets for O+'),
('PLATELETS', 'AB_NEG', 'AB_NEG', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'AB_NEG', 'AB_POS', 'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'AB- platelets compatible for AB+'),
('PLATELETS', 'AB_NEG', 'A_NEG',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB- platelets for A-'),
('PLATELETS', 'AB_NEG', 'A_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB- platelets for A+'),
('PLATELETS', 'AB_NEG', 'B_NEG',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB- platelets for B-'),
('PLATELETS', 'AB_NEG', 'B_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB- platelets for B+'),
('PLATELETS', 'AB_NEG', 'O_NEG',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB- platelets for O-'),
('PLATELETS', 'AB_NEG', 'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB- platelets for O+'),
('PLATELETS', 'AB_POS', 'AB_POS', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Exact ABO/RhD platelet match'),
('PLATELETS', 'AB_POS', 'A_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB+ platelets for A+'),
('PLATELETS', 'AB_POS', 'B_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB+ platelets for B+'),
('PLATELETS', 'AB_POS', 'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Plasma-compatible AB+ platelets for O+'),
('PLATELETS', 'O_POS',  'O_NEG',  'EMERGENCY_ALTERNATIVE', 3, TRUE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Platelet Transfusion Guidelines', 'Rh+ platelets for Rh- recipient requires RhIG prophylaxis review'),

-- ----------------------------------------------------------------------------
-- 5. CRYOPRECIPITATE - Exact & Plasma-compatible preferred
-- ----------------------------------------------------------------------------
('CRYOPRECIPITATE', 'O_NEG',  'O_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'O_POS',  'O_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'A_NEG',  'A_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'A_POS',  'A_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'B_NEG',  'B_NEG',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'B_POS',  'B_POS',  'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'AB_NEG', 'AB_NEG', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'AB_POS', 'AB_POS', 'EXACT_MATCH', 1, FALSE, 'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Exact match cryoprecipitate'),
('CRYOPRECIPITATE', 'AB_POS', 'A_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Plasma-compatible cryoprecipitate'),
('CRYOPRECIPITATE', 'AB_POS', 'B_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Plasma-compatible cryoprecipitate'),
('CRYOPRECIPITATE', 'AB_POS', 'O_POS',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Plasma-compatible cryoprecipitate'),
('CRYOPRECIPITATE', 'AB_NEG', 'O_NEG',  'COMPATIBLE',  2, TRUE,  'VALIDATED', 'Dr. A. Kulkarni (Demo Seed)', 'MD Transfusion Medicine (Synthetic Reviewer)', '2026-01-15 10:00:00', 'NBTC/AABB Cryoprecipitate Protocol', 'Plasma-compatible cryoprecipitate');
