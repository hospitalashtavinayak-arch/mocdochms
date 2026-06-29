CREATE SCHEMA IF NOT EXISTS master;

CREATE TABLE master.unit (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    unit_code VARCHAR(40) NOT NULL,
    unit_name VARCHAR(150) NOT NULL,
    department_id BIGINT NOT NULL REFERENCES master.department(id),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_unit_code UNIQUE (branch_id, unit_code)
);

CREATE TABLE master.designation (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    designation_code VARCHAR(40) NOT NULL,
    designation_name VARCHAR(150) NOT NULL,
    designation_group VARCHAR(40) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_designation_code UNIQUE (branch_id, designation_code),
    CONSTRAINT chk_designation_group CHECK (designation_group IN ('DOCTOR', 'NURSING', 'PARAMEDICAL', 'ADMIN', 'BILLING', 'ACCOUNTS', 'PHARMACY', 'HOUSEKEEPING', 'OTHER'))
);

CREATE TABLE master.patient_category (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    category_code VARCHAR(40) NOT NULL,
    category_name VARCHAR(150) NOT NULL,
    payer_type VARCHAR(40) NOT NULL,
    credit_allowed BOOLEAN NOT NULL DEFAULT false,
    approval_required BOOLEAN NOT NULL DEFAULT false,
    document_required BOOLEAN NOT NULL DEFAULT false,
    default_billing_mode VARCHAR(30) NOT NULL DEFAULT 'CASH',
    active BOOLEAN NOT NULL DEFAULT true,
    sort_order INT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_patient_category_code UNIQUE (branch_id, category_code),
    CONSTRAINT chk_patient_payer_type CHECK (payer_type IN ('SELF', 'INSURANCE', 'TPA', 'GOVERNMENT', 'CORPORATE', 'STAFF', 'CHARITY', 'OTHER')),
    CONSTRAINT chk_patient_billing_mode CHECK (default_billing_mode IN ('CASH', 'CASHLESS', 'CREDIT'))
);

CREATE TABLE master.visit_category (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    category_code VARCHAR(40) NOT NULL,
    category_name VARCHAR(150) NOT NULL,
    validity_days INT,
    charge_required BOOLEAN NOT NULL DEFAULT true,
    registration_fee_required BOOLEAN NOT NULL DEFAULT false,
    consultation_fee_required BOOLEAN NOT NULL DEFAULT false,
    requires_old_visit BOOLEAN NOT NULL DEFAULT false,
    requires_doctor BOOLEAN NOT NULL DEFAULT true,
    emergency_flag BOOLEAN NOT NULL DEFAULT false,
    queue_priority INT NOT NULL DEFAULT 1,
    active BOOLEAN NOT NULL DEFAULT true,
    sort_order INT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_visit_category_code UNIQUE (branch_id, category_code),
    CONSTRAINT chk_visit_category_code CHECK (category_code IN ('NEW', 'REVISIT', 'RENEW', 'FOLLOW_UP', 'EMERGENCY', 'CROSS_CONSULT')),
    CONSTRAINT chk_visit_category_numbers CHECK ((validity_days IS NULL OR validity_days >= 0) AND queue_priority >= 1)
);

CREATE TABLE master.service_group (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    group_code VARCHAR(40) NOT NULL,
    group_name VARCHAR(150) NOT NULL,
    group_type VARCHAR(40) NOT NULL,
    parent_group_id BIGINT REFERENCES master.service_group(id),
    active BOOLEAN NOT NULL DEFAULT true,
    sort_order INT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_service_group_code UNIQUE (branch_id, group_code),
    CONSTRAINT chk_service_group_type CHECK (group_type IN ('OPD', 'IPD', 'LAB', 'RADIOLOGY', 'PROCEDURE', 'PHARMACY', 'PACKAGE', 'OTHER'))
);

CREATE TABLE master.service_master (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    service_code VARCHAR(40) NOT NULL,
    service_name VARCHAR(200) NOT NULL,
    service_group_id BIGINT NOT NULL REFERENCES master.service_group(id),
    service_type VARCHAR(40) NOT NULL,
    department_id BIGINT REFERENCES master.department(id),
    doctor_required BOOLEAN NOT NULL DEFAULT false,
    taxable BOOLEAN NOT NULL DEFAULT false,
    tax_category VARCHAR(80),
    gst_rate NUMERIC(5,2) DEFAULT 0,
    billable BOOLEAN NOT NULL DEFAULT true,
    auto_post_account BOOLEAN NOT NULL DEFAULT false,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_service_code UNIQUE (branch_id, service_code),
    CONSTRAINT chk_service_type CHECK (service_type IN ('REGISTRATION', 'CONSULTATION', 'LAB', 'RADIOLOGY', 'PROCEDURE', 'BED', 'NURSING', 'OT', 'PACKAGE', 'PHARMACY', 'OTHER')),
    CONSTRAINT chk_service_gst CHECK (gst_rate IS NULL OR gst_rate BETWEEN 0 AND 100)
);

CREATE TABLE master.tariff_plan (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    tariff_code VARCHAR(40) NOT NULL,
    tariff_name VARCHAR(150) NOT NULL,
    payer_type VARCHAR(40) NOT NULL,
    patient_category_id BIGINT REFERENCES master.patient_category(id),
    corporate_id BIGINT,
    valid_from DATE NOT NULL,
    valid_to DATE,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_tariff_code UNIQUE (branch_id, tariff_code),
    CONSTRAINT chk_tariff_payer_type CHECK (payer_type IN ('SELF', 'TPA', 'INSURANCE', 'GOVERNMENT', 'CORPORATE', 'STAFF')),
    CONSTRAINT chk_tariff_dates CHECK (valid_to IS NULL OR valid_to >= valid_from)
);

CREATE TABLE master.service_rate (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    tariff_plan_id BIGINT NOT NULL REFERENCES master.tariff_plan(id),
    service_id BIGINT NOT NULL REFERENCES master.service_master(id),
    rate NUMERIC(14,2) NOT NULL,
    emergency_rate NUMERIC(14,2),
    night_rate NUMERIC(14,2),
    effective_from DATE NOT NULL,
    effective_to DATE,
    approval_required BOOLEAN NOT NULL DEFAULT false,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_service_rate_amount CHECK (rate >= 0 AND (emergency_rate IS NULL OR emergency_rate >= 0) AND (night_rate IS NULL OR night_rate >= 0)),
    CONSTRAINT chk_service_rate_dates CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE TABLE master.visit_policy (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    visit_category_id BIGINT NOT NULL REFERENCES master.visit_category(id),
    patient_category_id BIGINT REFERENCES master.patient_category(id),
    same_doctor_required BOOLEAN NOT NULL DEFAULT false,
    same_department_required BOOLEAN NOT NULL DEFAULT false,
    allow_multiple_same_day BOOLEAN NOT NULL DEFAULT false,
    auto_create_bill BOOLEAN NOT NULL DEFAULT false,
    auto_generate_token BOOLEAN NOT NULL DEFAULT true,
    registration_service_id BIGINT REFERENCES master.service_master(id),
    consultation_service_id BIGINT REFERENCES master.service_master(id),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_visit_policy UNIQUE (branch_id, visit_category_id, patient_category_id)
);

CREATE TABLE master.discount_policy (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    policy_code VARCHAR(40) NOT NULL,
    policy_name VARCHAR(150) NOT NULL,
    patient_category_id BIGINT REFERENCES master.patient_category(id),
    service_group_id BIGINT REFERENCES master.service_group(id),
    service_id BIGINT REFERENCES master.service_master(id),
    discount_type VARCHAR(30) NOT NULL,
    discount_value NUMERIC(14,2) NOT NULL,
    max_discount_amount NUMERIC(14,2),
    approval_required BOOLEAN NOT NULL DEFAULT false,
    workflow_code VARCHAR(80),
    valid_from DATE NOT NULL,
    valid_to DATE,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_discount_policy_code UNIQUE (branch_id, policy_code),
    CONSTRAINT chk_discount_type CHECK (discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT')),
    CONSTRAINT chk_discount_value CHECK (discount_value >= 0 AND (max_discount_amount IS NULL OR max_discount_amount >= 0)),
    CONSTRAINT chk_discount_dates CHECK (valid_to IS NULL OR valid_to >= valid_from)
);

CREATE TABLE master.print_template (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    template_code VARCHAR(40) NOT NULL,
    template_name VARCHAR(150) NOT NULL,
    template_type VARCHAR(60) NOT NULL,
    paper_size VARCHAR(30) NOT NULL DEFAULT 'A4',
    orientation VARCHAR(30) NOT NULL DEFAULT 'PORTRAIT',
    header_enabled BOOLEAN NOT NULL DEFAULT true,
    footer_enabled BOOLEAN NOT NULL DEFAULT true,
    template_body TEXT NOT NULL,
    default_template BOOLEAN NOT NULL DEFAULT false,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_print_template_code UNIQUE (branch_id, template_code),
    CONSTRAINT chk_print_template_type CHECK (template_type IN ('OPD_SLIP', 'PRESCRIPTION', 'BILL', 'RECEIPT', 'LAB_REPORT', 'RADIOLOGY_REPORT', 'DISCHARGE_SUMMARY', 'PHARMACY_BILL')),
    CONSTRAINT chk_print_paper_size CHECK (paper_size IN ('A4', 'A5', 'THERMAL_80MM', 'THERMAL_58MM')),
    CONSTRAINT chk_print_orientation CHECK (orientation IN ('PORTRAIT', 'LANDSCAPE'))
);

CREATE UNIQUE INDEX uk_print_template_default
ON master.print_template(branch_id, template_type)
WHERE default_template = true AND active = true AND deleted = false;

CREATE INDEX idx_unit_branch ON master.unit(branch_id, unit_name) WHERE deleted = false;
CREATE INDEX idx_designation_branch ON master.designation(branch_id, designation_name) WHERE deleted = false;
CREATE INDEX idx_patient_category_branch ON master.patient_category(branch_id, category_name) WHERE deleted = false;
CREATE INDEX idx_visit_category_branch ON master.visit_category(branch_id, sort_order) WHERE deleted = false;
CREATE INDEX idx_service_group_branch ON master.service_group(branch_id, group_name) WHERE deleted = false;
CREATE INDEX idx_service_master_branch ON master.service_master(branch_id, service_name) WHERE deleted = false;
CREATE INDEX idx_tariff_plan_resolve ON master.tariff_plan(branch_id, patient_category_id, corporate_id, valid_from) WHERE deleted = false;
CREATE INDEX idx_service_rate_resolve ON master.service_rate(branch_id, tariff_plan_id, service_id, effective_from) WHERE deleted = false;
CREATE INDEX idx_visit_policy_resolve ON master.visit_policy(branch_id, visit_category_id, patient_category_id) WHERE deleted = false;
CREATE INDEX idx_discount_policy_resolve ON master.discount_policy(branch_id, patient_category_id, service_group_id, service_id, valid_from) WHERE deleted = false;
