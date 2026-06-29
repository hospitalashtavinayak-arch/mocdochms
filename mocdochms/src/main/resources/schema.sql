CREATE SCHEMA IF NOT EXISTS core;
CREATE SCHEMA IF NOT EXISTS master;

CREATE TABLE IF NOT EXISTS core.branch (
    id BIGSERIAL PRIMARY KEY
);

INSERT INTO core.branch (id)
VALUES (1)
ON CONFLICT (id) DO NOTHING;

CREATE TABLE IF NOT EXISTS master.corporate (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES core.branch(id),
    corporate_code VARCHAR(40) NOT NULL,
    corporate_name VARCHAR(200) NOT NULL,
    corporate_type VARCHAR(50) NOT NULL,
    contact_person VARCHAR(150),
    mobile VARCHAR(20),
    email VARCHAR(120),
    gstin VARCHAR(20),
    pan_no VARCHAR(20),
    address_line1 VARCHAR(200),
    address_line2 VARCHAR(200),
    city VARCHAR(100),
    district VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    credit_allowed BOOLEAN NOT NULL DEFAULT true,
    credit_limit NUMERIC(14,2) NOT NULL DEFAULT 0,
    credit_days INT NOT NULL DEFAULT 0,
    approval_required BOOLEAN NOT NULL DEFAULT true,
    document_required BOOLEAN NOT NULL DEFAULT true,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ,
    updated_by BIGINT,
    deleted BOOLEAN NOT NULL DEFAULT false,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_corporate_code UNIQUE (branch_id, corporate_code),
    CONSTRAINT chk_corporate_type CHECK (corporate_type IN ('CORPORATE', 'TPA', 'INSURANCE', 'GOVERNMENT', 'PSU', 'RAILWAY', 'ECHS', 'CGHS', 'ESIC', 'AYUSHMAN', 'OTHER')),
    CONSTRAINT chk_corporate_credit CHECK (credit_limit >= 0 AND credit_days >= 0)
);

CREATE INDEX IF NOT EXISTS idx_corporate_branch
ON master.corporate(branch_id, corporate_name)
WHERE deleted = false;
