CREATE SCHEMA IF NOT EXISTS ipd;

CREATE TABLE ipd.ipd_ward (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    ward_code VARCHAR(40) NOT NULL,
    ward_name VARCHAR(150) NOT NULL,
    ward_type VARCHAR(40) NOT NULL,
    department_id BIGINT,
    gender_restriction VARCHAR(20) DEFAULT 'ANY',
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_ipd_ward_code UNIQUE (branch_id, ward_code)
);

CREATE TABLE ipd.ipd_room (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    ward_id BIGINT NOT NULL REFERENCES ipd.ipd_ward(id),
    room_code VARCHAR(40) NOT NULL,
    room_name VARCHAR(150) NOT NULL,
    room_type VARCHAR(40) NOT NULL,
    floor_no VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_ipd_room_code UNIQUE (branch_id, room_code)
);

CREATE TABLE ipd.ipd_bed (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    ward_id BIGINT NOT NULL REFERENCES ipd.ipd_ward(id),
    room_id BIGINT REFERENCES ipd.ipd_room(id),
    bed_code VARCHAR(40) NOT NULL,
    bed_name VARCHAR(100) NOT NULL,
    bed_type VARCHAR(40) NOT NULL,
    service_id BIGINT,
    bed_status VARCHAR(40) NOT NULL DEFAULT 'AVAILABLE',
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_ipd_bed_code UNIQUE (branch_id, bed_code),
    CONSTRAINT chk_ipd_bed_status CHECK (bed_status IN ('AVAILABLE', 'OCCUPIED', 'RESERVED', 'HOUSEKEEPING', 'MAINTENANCE', 'BLOCKED'))
);

CREATE TABLE ipd.ipd_admission (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    ipd_no VARCHAR(50) NOT NULL,
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    patient_category_id BIGINT,
    billing_mode VARCHAR(30) NOT NULL DEFAULT 'CASH',
    corporate_id BIGINT,
    corporate_agreement_id BIGINT,
    admission_date DATE NOT NULL DEFAULT CURRENT_DATE,
    admission_time TIME NOT NULL DEFAULT CURRENT_TIME,
    admission_type VARCHAR(40) NOT NULL DEFAULT 'PLANNED',
    admission_source VARCHAR(40) NOT NULL DEFAULT 'OPD',
    department_id BIGINT NOT NULL,
    admitting_doctor_id BIGINT NOT NULL,
    treating_doctor_id BIGINT,
    referral_source_id BIGINT,
    provisional_diagnosis VARCHAR(500),
    chief_complaint VARCHAR(500),
    medico_legal_flag BOOLEAN NOT NULL DEFAULT false,
    emergency_flag BOOLEAN NOT NULL DEFAULT false,
    current_ward_id BIGINT,
    current_room_id BIGINT,
    current_bed_id BIGINT,
    admission_status VARCHAR(40) NOT NULL DEFAULT 'ADMITTED',
    billing_status VARCHAR(40) NOT NULL DEFAULT 'OPEN',
    discharge_date DATE,
    discharge_time TIME,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_ipd_admission_no UNIQUE (branch_id, ipd_no)
);

CREATE TABLE ipd.ipd_bed_allocation (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    ward_id BIGINT NOT NULL REFERENCES ipd.ipd_ward(id),
    room_id BIGINT REFERENCES ipd.ipd_room(id),
    bed_id BIGINT NOT NULL REFERENCES ipd.ipd_bed(id),
    allocation_start_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    allocation_end_at TIMESTAMPTZ,
    allocation_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    allocation_reason VARCHAR(300),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_ipd_active_bed_allocation
ON ipd.ipd_bed_allocation(bed_id)
WHERE allocation_status = 'ACTIVE' AND deleted = false;

CREATE TABLE ipd.ipd_ward_transfer (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    from_ward_id BIGINT REFERENCES ipd.ipd_ward(id),
    from_room_id BIGINT REFERENCES ipd.ipd_room(id),
    from_bed_id BIGINT REFERENCES ipd.ipd_bed(id),
    to_ward_id BIGINT NOT NULL REFERENCES ipd.ipd_ward(id),
    to_room_id BIGINT REFERENCES ipd.ipd_room(id),
    to_bed_id BIGINT NOT NULL REFERENCES ipd.ipd_bed(id),
    transfer_reason VARCHAR(500),
    transfer_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    transfer_status VARCHAR(40) NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_doctor_visit (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    doctor_id BIGINT NOT NULL,
    round_date DATE NOT NULL DEFAULT CURRENT_DATE,
    round_time TIME NOT NULL DEFAULT CURRENT_TIME,
    round_type VARCHAR(40) NOT NULL DEFAULT 'ROUTINE',
    clinical_note TEXT,
    treatment_advice TEXT,
    charge_required BOOLEAN NOT NULL DEFAULT true,
    ipd_charge_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_nursing_note (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    note_date DATE NOT NULL DEFAULT CURRENT_DATE,
    note_time TIME NOT NULL DEFAULT CURRENT_TIME,
    note_type VARCHAR(40) NOT NULL DEFAULT 'GENERAL',
    note_text TEXT NOT NULL,
    recorded_by BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_medication_order (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    doctor_id BIGINT,
    item_id BIGINT,
    medicine_name VARCHAR(250) NOT NULL,
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    route VARCHAR(50),
    duration_days INT,
    ordered_quantity NUMERIC(12,2),
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    order_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_medication_administration (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    medication_order_id BIGINT REFERENCES ipd.ipd_medication_order(id),
    item_id BIGINT,
    administered_quantity NUMERIC(12,2),
    administered_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    administered_by BIGINT,
    administration_status VARCHAR(40) NOT NULL DEFAULT 'GIVEN',
    remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_service_posting (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    charge_date DATE NOT NULL DEFAULT CURRENT_DATE,
    charge_time TIME NOT NULL DEFAULT CURRENT_TIME,
    source_module VARCHAR(40) NOT NULL DEFAULT 'IPD',
    source_entity_name VARCHAR(100),
    source_entity_id BIGINT,
    service_id BIGINT,
    service_code VARCHAR(50),
    service_name VARCHAR(250) NOT NULL,
    doctor_id BIGINT,
    department_id BIGINT,
    quantity NUMERIC(12,2) NOT NULL DEFAULT 1,
    rate NUMERIC(14,2) NOT NULL DEFAULT 0,
    gross_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    taxable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    tax_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    bill_id BIGINT,
    bill_line_id BIGINT,
    charge_status VARCHAR(40) NOT NULL DEFAULT 'UNBILLED',
    remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_ipd_bed_service_posting_per_day
ON ipd.ipd_service_posting(admission_id, source_module, source_entity_id, charge_date)
WHERE source_module = 'BED' AND charge_status <> 'CANCELLED' AND deleted = false;

CREATE TABLE ipd.ipd_consumable_posting (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    item_id BIGINT,
    item_code VARCHAR(50),
    item_name VARCHAR(250) NOT NULL,
    quantity NUMERIC(12,2) NOT NULL DEFAULT 1,
    rate NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    posting_date DATE NOT NULL DEFAULT CURRENT_DATE,
    posting_status VARCHAR(40) NOT NULL DEFAULT 'UNBILLED',
    bill_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_vital_chart (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    temperature_c NUMERIC(5,2),
    pulse_per_min INT,
    respiratory_rate INT,
    systolic_bp INT,
    diastolic_bp INT,
    spo2_percent NUMERIC(5,2),
    blood_sugar_random NUMERIC(6,2),
    pain_score INT,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    recorded_by BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE ipd.ipd_discharge_summary (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    treating_doctor_id BIGINT NOT NULL,
    admission_diagnosis TEXT,
    final_diagnosis TEXT,
    hospital_course TEXT,
    procedures_done TEXT,
    investigations_summary TEXT,
    condition_on_discharge TEXT,
    discharge_advice TEXT,
    follow_up_advice TEXT,
    discharge_medication TEXT,
    summary_status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    signed_at TIMESTAMPTZ,
    signed_by BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_ipd_discharge_summary_admission UNIQUE (admission_id)
);

CREATE TABLE ipd.ipd_discharge_clearance (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    clearance_type VARCHAR(40) NOT NULL,
    clearance_status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(500),
    cleared_by BIGINT,
    cleared_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    CONSTRAINT uk_ipd_discharge_clearance_type UNIQUE (admission_id, clearance_type)
);

CREATE TABLE ipd.ipd_final_bill (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    admission_id BIGINT NOT NULL REFERENCES ipd.ipd_admission(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    gross_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    advance_adjusted NUMERIC(14,2) NOT NULL DEFAULT 0,
    due_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    final_bill_status VARCHAR(40) NOT NULL DEFAULT 'GENERATED',
    generated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    generated_by BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_ipd_final_bill_admission UNIQUE (admission_id),
    CONSTRAINT uk_ipd_final_bill_bill UNIQUE (bill_id)
);

CREATE INDEX idx_ipd_admission_patient ON ipd.ipd_admission(patient_id, admission_date DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_bed_allocation_admission ON ipd.ipd_bed_allocation(admission_id, allocation_start_at DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_ward_transfer_admission ON ipd.ipd_ward_transfer(admission_id, transfer_at DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_doctor_visit_admission ON ipd.ipd_doctor_visit(admission_id, round_date DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_nursing_note_admission ON ipd.ipd_nursing_note(admission_id, note_date DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_medication_order_admission ON ipd.ipd_medication_order(admission_id, order_date DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_service_posting_admission ON ipd.ipd_service_posting(admission_id, charge_status, charge_date) WHERE deleted = false;
CREATE INDEX idx_ipd_consumable_posting_admission ON ipd.ipd_consumable_posting(admission_id, posting_status, posting_date) WHERE deleted = false;
CREATE INDEX idx_ipd_vital_chart_admission ON ipd.ipd_vital_chart(admission_id, recorded_at DESC) WHERE deleted = false;
CREATE INDEX idx_ipd_discharge_clearance_admission ON ipd.ipd_discharge_clearance(admission_id, clearance_status);
