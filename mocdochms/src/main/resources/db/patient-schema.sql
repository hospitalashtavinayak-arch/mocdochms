CREATE SCHEMA IF NOT EXISTS patient;

CREATE TABLE patient.patient (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    patient_no VARCHAR(50) NOT NULL,
    title VARCHAR(20),
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100),
    display_name VARCHAR(250) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    date_of_birth DATE,
    age_years INT,
    age_months INT,
    age_days INT,
    age_text VARCHAR(50),
    blood_group VARCHAR(10),
    marital_status VARCHAR(30),
    occupation VARCHAR(120),
    current_patient_category_id BIGINT,
    current_corporate_id BIGINT,
    vip_flag BOOLEAN NOT NULL DEFAULT false,
    medico_legal_flag BOOLEAN NOT NULL DEFAULT false,
    unknown_patient_flag BOOLEAN NOT NULL DEFAULT false,
    registration_source VARCHAR(40) NOT NULL DEFAULT 'FRONT_DESK',
    patient_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    merged_into_patient_id BIGINT REFERENCES patient.patient(id),
    merged_at TIMESTAMPTZ,
    merged_by BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_patient_no UNIQUE (branch_id, patient_no),
    CONSTRAINT chk_patient_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER', 'UNKNOWN')),
    CONSTRAINT chk_patient_age CHECK (age_years IS NULL OR age_years BETWEEN 0 AND 130),
    CONSTRAINT chk_patient_status CHECK (patient_status IN ('ACTIVE', 'INACTIVE', 'MERGED', 'DECEASED', 'BLOCKED')),
    CONSTRAINT chk_registration_source CHECK (registration_source IN ('FRONT_DESK', 'OPD', 'IPD', 'EMERGENCY', 'ONLINE', 'ABDM', 'IMPORT'))
);

CREATE TABLE patient.patient_contact (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    mobile VARCHAR(20),
    alternate_mobile VARCHAR(20),
    email VARCHAR(120),
    address_line1 VARCHAR(200),
    address_line2 VARCHAR(200),
    village VARCHAR(100),
    city VARCHAR(100),
    district VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100) NOT NULL DEFAULT 'India',
    pincode VARCHAR(10),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_patient_contact UNIQUE (patient_id)
);

CREATE TABLE patient.patient_category_assignment (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    patient_category_id BIGINT NOT NULL,
    corporate_id BIGINT,
    policy_no VARCHAR(100),
    member_id VARCHAR(100),
    valid_from DATE NOT NULL DEFAULT CURRENT_DATE,
    valid_to DATE,
    primary_category BOOLEAN NOT NULL DEFAULT true,
    approval_status VARCHAR(40) NOT NULL DEFAULT 'APPROVED',
    workflow_instance_id BIGINT,
    remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_patient_category_dates CHECK (valid_to IS NULL OR valid_to >= valid_from),
    CONSTRAINT chk_patient_category_approval CHECK (approval_status IN ('DRAFT', 'REQUESTED', 'APPROVED', 'REJECTED', 'EXPIRED', 'CANCELLED'))
);

CREATE TABLE patient.patient_identifier (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    identifier_type VARCHAR(50) NOT NULL,
    identifier_value VARCHAR(120) NOT NULL,
    masked_value VARCHAR(120),
    verified BOOLEAN NOT NULL DEFAULT false,
    verified_at TIMESTAMPTZ,
    verified_by BIGINT,
    primary_identifier BOOLEAN NOT NULL DEFAULT false,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_patient_identifier UNIQUE (branch_id, identifier_type, identifier_value),
    CONSTRAINT chk_identifier_type CHECK (identifier_type IN ('ABHA', 'AADHAAR_LAST4', 'AYUSHMAN_CARD', 'MOBILE', 'OLD_UHID', 'INSURANCE_MEMBER_ID', 'CORPORATE_EMPLOYEE_ID', 'PASSPORT', 'VOTER_ID', 'OTHER'))
);

CREATE TABLE patient.emergency_contact (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    contact_name VARCHAR(150) NOT NULL,
    relation VARCHAR(50),
    mobile VARCHAR(20) NOT NULL,
    alternate_mobile VARCHAR(20),
    address VARCHAR(300),
    primary_contact BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE patient.patient_document (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    document_type VARCHAR(60) NOT NULL,
    document_name VARCHAR(200) NOT NULL,
    file_name VARCHAR(250) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_mime_type VARCHAR(100),
    file_size_bytes BIGINT,
    related_module VARCHAR(50),
    related_entity_id BIGINT,
    verification_status VARCHAR(40) NOT NULL DEFAULT 'NOT_VERIFIED',
    verified_at TIMESTAMPTZ,
    verified_by BIGINT,
    remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_patient_document_type CHECK (document_type IN ('AADHAAR', 'ABHA', 'AYUSHMAN_CARD', 'INSURANCE_CARD', 'CORPORATE_LETTER', 'REFERRAL_LETTER', 'CONSENT_FORM', 'OLD_PRESCRIPTION', 'LAB_REPORT', 'DISCHARGE_SUMMARY', 'OTHER')),
    CONSTRAINT chk_document_verification_status CHECK (verification_status IN ('NOT_VERIFIED', 'VERIFIED', 'REJECTED', 'EXPIRED'))
);

CREATE TABLE patient.patient_duplicate_candidate (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    primary_patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    duplicate_patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    match_score NUMERIC(5,2) NOT NULL,
    match_reason VARCHAR(500),
    mobile_match BOOLEAN NOT NULL DEFAULT false,
    name_match BOOLEAN NOT NULL DEFAULT false,
    dob_match BOOLEAN NOT NULL DEFAULT false,
    gender_match BOOLEAN NOT NULL DEFAULT false,
    identifier_match BOOLEAN NOT NULL DEFAULT false,
    review_status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    reviewed_by BIGINT,
    reviewed_at TIMESTAMPTZ,
    review_remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    CONSTRAINT uk_duplicate_candidate UNIQUE (primary_patient_id, duplicate_patient_id),
    CONSTRAINT chk_duplicate_match_score CHECK (match_score BETWEEN 0 AND 100),
    CONSTRAINT chk_duplicate_review_status CHECK (review_status IN ('PENDING', 'CONFIRMED_DUPLICATE', 'NOT_DUPLICATE', 'MERGE_REQUESTED', 'MERGED', 'IGNORED')),
    CONSTRAINT chk_duplicate_not_same CHECK (primary_patient_id <> duplicate_patient_id)
);

CREATE TABLE patient.patient_merge_request (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    survivor_patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    duplicate_patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    duplicate_candidate_id BIGINT REFERENCES patient.patient_duplicate_candidate(id),
    merge_reason VARCHAR(500) NOT NULL,
    merge_status VARCHAR(40) NOT NULL DEFAULT 'REQUESTED',
    workflow_instance_id BIGINT,
    requested_by BIGINT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    approved_by BIGINT,
    approved_at TIMESTAMPTZ,
    merged_by BIGINT,
    merged_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT chk_merge_not_same CHECK (survivor_patient_id <> duplicate_patient_id),
    CONSTRAINT chk_merge_status CHECK (merge_status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'MERGED', 'CANCELLED'))
);

CREATE TABLE patient.patient_merge_audit (
    id BIGSERIAL PRIMARY KEY,
    merge_request_id BIGINT NOT NULL REFERENCES patient.patient_merge_request(id),
    source_patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    target_patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    entity_name VARCHAR(100) NOT NULL,
    entity_id BIGINT NOT NULL,
    action_taken VARCHAR(40) NOT NULL,
    old_value JSONB,
    new_value JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    CONSTRAINT chk_merge_audit_action CHECK (action_taken IN ('MOVED', 'UPDATED_REFERENCE', 'SKIPPED', 'CONFLICT'))
);

CREATE INDEX idx_patient_branch_no ON patient.patient(branch_id, patient_no) WHERE deleted = false;
CREATE INDEX idx_patient_name ON patient.patient(branch_id, lower(display_name)) WHERE deleted = false;
CREATE INDEX idx_patient_status ON patient.patient(branch_id, patient_status) WHERE deleted = false;
CREATE INDEX idx_patient_contact_mobile ON patient.patient_contact(mobile) WHERE deleted = false;
CREATE INDEX idx_patient_identifier ON patient.patient_identifier(branch_id, identifier_type, identifier_value) WHERE deleted = false;
CREATE INDEX idx_patient_category_assignment ON patient.patient_category_assignment(patient_id, valid_from DESC) WHERE deleted = false;
CREATE INDEX idx_patient_document ON patient.patient_document(patient_id, document_type) WHERE deleted = false;
CREATE INDEX idx_duplicate_candidate_primary ON patient.patient_duplicate_candidate(primary_patient_id, review_status);
CREATE INDEX idx_duplicate_candidate_duplicate ON patient.patient_duplicate_candidate(duplicate_patient_id, review_status);
