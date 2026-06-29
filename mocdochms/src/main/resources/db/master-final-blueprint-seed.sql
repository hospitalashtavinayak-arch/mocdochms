INSERT INTO master.patient_category
(branch_id, category_code, category_name, payer_type, credit_allowed, approval_required, document_required, default_billing_mode, sort_order)
VALUES
(1, 'GENERAL', 'General', 'SELF', false, false, false, 'CASH', 1),
(1, 'TPA', 'TPA', 'TPA', true, true, true, 'CASHLESS', 2),
(1, 'AYUSHMAN', 'Ayushman', 'GOVERNMENT', true, true, true, 'CASHLESS', 3),
(1, 'INSURANCE', 'Insurance', 'INSURANCE', true, true, true, 'CASHLESS', 4),
(1, 'CORPORATE', 'Corporate', 'CORPORATE', true, true, true, 'CREDIT', 5),
(1, 'STAFF', 'Staff', 'STAFF', true, false, true, 'CREDIT', 6),
(1, 'CHARITY', 'Charity', 'CHARITY', false, true, true, 'CASH', 7);

INSERT INTO master.visit_category
(branch_id, category_code, category_name, validity_days, charge_required, registration_fee_required, consultation_fee_required, requires_old_visit, requires_doctor, emergency_flag, queue_priority, sort_order)
VALUES
(1, 'NEW', 'New Visit', 0, true, true, true, false, true, false, 1, 1),
(1, 'REVISIT', 'Revisit', 7, false, false, false, true, true, false, 2, 2),
(1, 'FOLLOW_UP', 'Follow Up', 7, false, false, false, true, true, false, 3, 3),
(1, 'EMERGENCY', 'Emergency', 0, true, true, true, false, true, true, 0, 4),
(1, 'CROSS_CONSULT', 'Cross Consultation', 0, true, false, true, true, true, false, 2, 5);

INSERT INTO master.service_group
(branch_id, group_code, group_name, group_type, sort_order)
VALUES
(1, 'OPD_SERVICES', 'OPD Services', 'OPD', 1),
(1, 'IPD_SERVICES', 'IPD Services', 'IPD', 2),
(1, 'LAB_TESTS', 'Lab Tests', 'LAB', 3),
(1, 'RADIOLOGY', 'Radiology', 'RADIOLOGY', 4),
(1, 'PHARMACY', 'Pharmacy', 'PHARMACY', 5),
(1, 'BED_CHARGES', 'Bed Charges', 'IPD', 6),
(1, 'PROCEDURES', 'Procedures', 'PROCEDURE', 7);
