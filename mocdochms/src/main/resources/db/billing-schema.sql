CREATE SCHEMA IF NOT EXISTS billing;

CREATE TABLE billing.bill (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    bill_no VARCHAR(50) NOT NULL,
    bill_type VARCHAR(40) NOT NULL,
    bill_category VARCHAR(40) NOT NULL DEFAULT 'REGULAR',
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    opd_visit_id BIGINT,
    ipd_admission_id BIGINT,
    pharmacy_sale_id BIGINT,
    patient_category_id BIGINT,
    corporate_id BIGINT,
    tariff_plan_id BIGINT,
    bill_date DATE NOT NULL DEFAULT CURRENT_DATE,
    bill_time TIME NOT NULL DEFAULT CURRENT_TIME,
    gross_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    taxable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    tax_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    round_off_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    paid_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    advance_adjusted NUMERIC(14,2) NOT NULL DEFAULT 0,
    due_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    patient_payable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    payer_payable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    bill_status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    payment_status VARCHAR(40) NOT NULL DEFAULT 'UNPAID',
    remarks VARCHAR(500),
    finalized_at TIMESTAMPTZ,
    finalized_by BIGINT,
    cancelled_at TIMESTAMPTZ,
    cancelled_by BIGINT,
    cancellation_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_bill_no UNIQUE (branch_id, bill_no),
    CONSTRAINT chk_bill_type CHECK (bill_type IN ('OPD', 'IPD', 'LAB', 'RADIOLOGY', 'PHARMACY', 'ADVANCE', 'MISC')),
    CONSTRAINT chk_bill_category CHECK (bill_category IN ('REGULAR', 'INTERIM', 'FINAL', 'CREDIT', 'CORPORATE', 'INSURANCE', 'PACKAGE')),
    CONSTRAINT chk_bill_status CHECK (bill_status IN ('DRAFT', 'FINALIZED', 'CANCEL_REQUESTED', 'CANCELLED', 'REVISED', 'REFUNDED')),
    CONSTRAINT chk_payment_status CHECK (payment_status IN ('UNPAID', 'PART_PAID', 'PAID', 'CREDIT', 'REFUNDED', 'WRITTEN_OFF')),
    CONSTRAINT chk_bill_amounts CHECK (
        gross_amount >= 0 AND discount_amount >= 0 AND taxable_amount >= 0 AND tax_amount >= 0
        AND net_amount >= 0 AND paid_amount >= 0 AND advance_adjusted >= 0 AND due_amount >= 0
        AND patient_payable_amount >= 0 AND payer_payable_amount >= 0
    )
);

CREATE TABLE billing.bill_line (
    id BIGSERIAL PRIMARY KEY,
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    line_no INT NOT NULL,
    source_module VARCHAR(40) NOT NULL,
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
    discount_percent NUMERIC(5,2) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    taxable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    tax_percent NUMERIC(5,2) NOT NULL DEFAULT 0,
    tax_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    patient_payable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    payer_payable_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    line_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_bill_line_no UNIQUE (bill_id, line_no),
    CONSTRAINT chk_bill_line_source CHECK (source_module IN ('OPD', 'IPD', 'LAB', 'RADIOLOGY', 'PHARMACY', 'MANUAL', 'PACKAGE')),
    CONSTRAINT chk_bill_line_status CHECK (line_status IN ('ACTIVE', 'CANCELLED', 'REVERSED')),
    CONSTRAINT chk_bill_line_amounts CHECK (
        quantity > 0 AND rate >= 0 AND gross_amount >= 0
        AND discount_percent BETWEEN 0 AND 100 AND discount_amount >= 0
        AND taxable_amount >= 0 AND tax_percent BETWEEN 0 AND 100 AND tax_amount >= 0
        AND net_amount >= 0 AND patient_payable_amount >= 0 AND payer_payable_amount >= 0
    )
);

CREATE TABLE billing.receipt (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    receipt_no VARCHAR(50) NOT NULL,
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    corporate_id BIGINT,
    receipt_date DATE NOT NULL DEFAULT CURRENT_DATE,
    receipt_time TIME NOT NULL DEFAULT CURRENT_TIME,
    receipt_type VARCHAR(40) NOT NULL DEFAULT 'BILL_PAYMENT',
    amount NUMERIC(14,2) NOT NULL,
    payment_mode VARCHAR(40) NOT NULL,
    payment_reference_no VARCHAR(120),
    bank_name VARCHAR(150),
    card_last4 VARCHAR(4),
    upi_id VARCHAR(120),
    receipt_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    remarks VARCHAR(500),
    cancelled_at TIMESTAMPTZ,
    cancelled_by BIGINT,
    cancellation_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_receipt_no UNIQUE (branch_id, receipt_no),
    CONSTRAINT chk_receipt_type CHECK (receipt_type IN ('BILL_PAYMENT', 'ADVANCE', 'CORPORATE_PAYMENT', 'INSURANCE_SETTLEMENT', 'REFUND_ADJUSTMENT')),
    CONSTRAINT chk_payment_mode CHECK (payment_mode IN ('CASH', 'CARD', 'UPI', 'BANK_TRANSFER', 'CHEQUE', 'CREDIT', 'INSURANCE', 'CORPORATE')),
    CONSTRAINT chk_receipt_status CHECK (receipt_status IN ('ACTIVE', 'CANCEL_REQUESTED', 'CANCELLED', 'BOUNCED')),
    CONSTRAINT chk_receipt_amount CHECK (amount > 0)
);

CREATE TABLE billing.payment_allocation (
    id BIGSERIAL PRIMARY KEY,
    receipt_id BIGINT NOT NULL REFERENCES billing.receipt(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    allocated_amount NUMERIC(14,2) NOT NULL,
    allocation_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    CONSTRAINT uk_payment_allocation UNIQUE (receipt_id, bill_id),
    CONSTRAINT chk_allocated_amount CHECK (allocated_amount > 0),
    CONSTRAINT chk_allocation_status CHECK (allocation_status IN ('ACTIVE', 'CANCELLED', 'REVERSED'))
);

CREATE TABLE billing.patient_advance (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    advance_no VARCHAR(50) NOT NULL,
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    ipd_admission_id BIGINT,
    receipt_id BIGINT REFERENCES billing.receipt(id),
    advance_date DATE NOT NULL DEFAULT CURRENT_DATE,
    advance_amount NUMERIC(14,2) NOT NULL,
    adjusted_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    refunded_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    balance_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    advance_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    remarks VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_patient_advance_no UNIQUE (branch_id, advance_no),
    CONSTRAINT chk_advance_status CHECK (advance_status IN ('ACTIVE', 'ADJUSTED', 'REFUNDED', 'CANCELLED')),
    CONSTRAINT chk_advance_amounts CHECK (advance_amount > 0 AND adjusted_amount >= 0 AND refunded_amount >= 0 AND balance_amount >= 0)
);

CREATE TABLE billing.advance_adjustment (
    id BIGSERIAL PRIMARY KEY,
    patient_advance_id BIGINT NOT NULL REFERENCES billing.patient_advance(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    adjusted_amount NUMERIC(14,2) NOT NULL,
    adjustment_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    CONSTRAINT uk_advance_bill_adjustment UNIQUE (patient_advance_id, bill_id),
    CONSTRAINT chk_adjusted_amount CHECK (adjusted_amount > 0),
    CONSTRAINT chk_adjustment_status CHECK (adjustment_status IN ('ACTIVE', 'CANCELLED', 'REVERSED'))
);

CREATE TABLE billing.discount_request (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    requested_discount_type VARCHAR(40) NOT NULL,
    requested_value NUMERIC(14,2) NOT NULL,
    requested_amount NUMERIC(14,2) NOT NULL,
    approved_amount NUMERIC(14,2),
    reason VARCHAR(500) NOT NULL,
    workflow_instance_id BIGINT,
    request_status VARCHAR(40) NOT NULL DEFAULT 'REQUESTED',
    requested_by BIGINT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    approved_by BIGINT,
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT chk_discount_request_type CHECK (requested_discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT')),
    CONSTRAINT chk_discount_request_status CHECK (request_status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'CANCELLED', 'APPLIED')),
    CONSTRAINT chk_discount_request_amount CHECK (requested_value >= 0 AND requested_amount > 0 AND (approved_amount IS NULL OR approved_amount >= 0))
);

CREATE TABLE billing.refund (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    refund_no VARCHAR(50) NOT NULL,
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    bill_id BIGINT,
    receipt_id BIGINT,
    patient_advance_id BIGINT,
    refund_date DATE NOT NULL DEFAULT CURRENT_DATE,
    refund_amount NUMERIC(14,2) NOT NULL,
    refund_mode VARCHAR(40) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    workflow_instance_id BIGINT,
    refund_status VARCHAR(40) NOT NULL DEFAULT 'REQUESTED',
    requested_by BIGINT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    approved_by BIGINT,
    approved_at TIMESTAMPTZ,
    paid_by BIGINT,
    paid_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT uk_refund_no UNIQUE (branch_id, refund_no),
    CONSTRAINT chk_refund_amount CHECK (refund_amount > 0),
    CONSTRAINT chk_refund_mode CHECK (refund_mode IN ('CASH', 'UPI', 'BANK_TRANSFER', 'CARD_REVERSAL')),
    CONSTRAINT chk_refund_status CHECK (refund_status IN ('REQUESTED', 'APPROVED', 'PAID', 'REJECTED', 'CANCELLED'))
);

CREATE TABLE billing.bill_cancellation_request (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    cancellation_reason VARCHAR(500) NOT NULL,
    workflow_instance_id BIGINT,
    request_status VARCHAR(40) NOT NULL DEFAULT 'REQUESTED',
    requested_by BIGINT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    approved_by BIGINT,
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT chk_bill_cancel_request_status CHECK (request_status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'CANCELLED', 'APPLIED'))
);

CREATE TABLE billing.payer_split (
    id BIGSERIAL PRIMARY KEY,
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    payer_type VARCHAR(40) NOT NULL,
    payer_id BIGINT,
    payable_amount NUMERIC(14,2) NOT NULL,
    paid_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    due_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    split_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    CONSTRAINT chk_payer_split_type CHECK (payer_type IN ('PATIENT', 'CORPORATE', 'TPA', 'INSURANCE', 'GOVERNMENT')),
    CONSTRAINT chk_payer_split_amount CHECK (payable_amount >= 0 AND paid_amount >= 0 AND due_amount >= 0),
    CONSTRAINT chk_payer_split_status CHECK (split_status IN ('ACTIVE', 'CANCELLED', 'SETTLED', 'WRITTEN_OFF'))
);

CREATE TABLE billing.corporate_invoice (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    invoice_no VARCHAR(50) NOT NULL,
    corporate_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL DEFAULT CURRENT_DATE,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    gross_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    net_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    received_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    due_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    invoice_status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_corporate_invoice_no UNIQUE (branch_id, invoice_no),
    CONSTRAINT chk_corporate_invoice_dates CHECK (to_date >= from_date),
    CONSTRAINT chk_corporate_invoice_status CHECK (invoice_status IN ('DRAFT', 'FINALIZED', 'PART_RECEIVED', 'RECEIVED', 'CANCELLED'))
);

CREATE TABLE billing.corporate_invoice_line (
    id BIGSERIAL PRIMARY KEY,
    corporate_invoice_id BIGINT NOT NULL REFERENCES billing.corporate_invoice(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    bill_amount NUMERIC(14,2) NOT NULL,
    approved_amount NUMERIC(14,2),
    disallowed_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    line_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    CONSTRAINT uk_corporate_invoice_bill UNIQUE (corporate_invoice_id, bill_id),
    CONSTRAINT chk_corporate_invoice_line_amount CHECK (bill_amount >= 0 AND (approved_amount IS NULL OR approved_amount >= 0) AND disallowed_amount >= 0)
);

CREATE TABLE billing.credit_bill (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    financial_year_id BIGINT REFERENCES core.financial_year(id),
    bill_id BIGINT NOT NULL REFERENCES billing.bill(id),
    patient_id BIGINT NOT NULL REFERENCES patient.patient(id),
    corporate_id BIGINT,
    payer_id BIGINT,
    payer_type VARCHAR(40) NOT NULL,
    credit_date DATE NOT NULL DEFAULT CURRENT_DATE,
    credit_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    settled_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    due_amount NUMERIC(14,2) NOT NULL DEFAULT 0,
    credit_status VARCHAR(40) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_credit_bill_bill UNIQUE (bill_id),
    CONSTRAINT chk_credit_bill_payer_type CHECK (payer_type IN ('CORPORATE', 'TPA', 'INSURANCE', 'GOVERNMENT')),
    CONSTRAINT chk_credit_bill_status CHECK (credit_status IN ('OPEN', 'PART_SETTLED', 'SETTLED', 'WRITTEN_OFF', 'CANCELLED')),
    CONSTRAINT chk_credit_bill_amount CHECK (credit_amount >= 0 AND settled_amount >= 0 AND due_amount >= 0)
);

CREATE TABLE billing.accounting_posting (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    source_event VARCHAR(60) NOT NULL,
    source_table VARCHAR(100) NOT NULL,
    source_id BIGINT NOT NULL,
    amount NUMERIC(14,2) NOT NULL,
    posting_status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    voucher_id BIGINT,
    error_message TEXT,
    posted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_accounting_posting_source UNIQUE (source_event, source_table, source_id),
    CONSTRAINT chk_accounting_posting_status CHECK (posting_status IN ('PENDING', 'POSTED', 'FAILED', 'SKIPPED')),
    CONSTRAINT chk_accounting_posting_amount CHECK (amount >= 0)
);

CREATE INDEX idx_bill_patient ON billing.bill(patient_id, bill_date DESC) WHERE deleted = false;
CREATE INDEX idx_bill_opd_visit ON billing.bill(opd_visit_id) WHERE deleted = false;
CREATE INDEX idx_bill_ipd_admission ON billing.bill(ipd_admission_id) WHERE deleted = false;
CREATE INDEX idx_bill_status ON billing.bill(branch_id, bill_status, bill_date) WHERE deleted = false;
CREATE INDEX idx_bill_payment_status ON billing.bill(branch_id, payment_status, bill_date) WHERE deleted = false;
CREATE INDEX idx_bill_line_bill ON billing.bill_line(bill_id) WHERE deleted = false;
CREATE INDEX idx_receipt_patient ON billing.receipt(patient_id, receipt_date DESC) WHERE deleted = false;
CREATE INDEX idx_receipt_date ON billing.receipt(branch_id, receipt_date) WHERE deleted = false;
CREATE INDEX idx_payment_allocation_bill ON billing.payment_allocation(bill_id);
CREATE INDEX idx_payment_allocation_receipt ON billing.payment_allocation(receipt_id);
CREATE INDEX idx_patient_advance_patient ON billing.patient_advance(patient_id) WHERE deleted = false;
CREATE INDEX idx_corporate_invoice_corporate ON billing.corporate_invoice(corporate_id, invoice_date DESC) WHERE deleted = false;
CREATE INDEX idx_credit_bill_patient ON billing.credit_bill(patient_id, credit_date DESC) WHERE deleted = false;
CREATE INDEX idx_credit_bill_payer ON billing.credit_bill(payer_type, payer_id, credit_date DESC) WHERE deleted = false;
CREATE INDEX idx_accounting_posting_status ON billing.accounting_posting(branch_id, posting_status, created_at) WHERE deleted = false;
