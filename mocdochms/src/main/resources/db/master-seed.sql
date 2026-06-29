INSERT INTO master.department
(branch_id, department_code, department_name, department_type, opd_enabled, ipd_enabled, lab_enabled, radiology_enabled, billing_enabled, sort_order)
VALUES
(1, 'ORTHO', 'Orthopaedics', 'CLINICAL', true, true, false, false, false, 1),
(1, 'MED', 'General Medicine', 'CLINICAL', true, true, false, false, false, 2),
(1, 'PATH', 'Pathology', 'DIAGNOSTIC', false, false, true, false, false, 3),
(1, 'RAD', 'Radiology', 'DIAGNOSTIC', false, false, false, true, false, 4),
(1, 'BILL', 'Billing', 'BILLING', false, false, false, false, true, 5),
(1, 'ACCT', 'Accounts', 'ACCOUNTS', false, false, false, false, false, 6);

INSERT INTO master.complaint
(branch_id, complaint_code, complaint_name, complaint_group, severity_applicable, duration_required, sort_order)
VALUES
(1, 'FEVER', 'Fever', 'General', true, true, 1),
(1, 'COUGH', 'Cough', 'Respiratory', true, true, 2),
(1, 'CHEST_PAIN', 'Chest Pain', 'General', true, true, 3),
(1, 'BACK_PAIN', 'Back Pain', 'Orthopaedic', true, true, 4),
(1, 'KNEE_PAIN', 'Knee Pain', 'Orthopaedic', true, true, 5),
(1, 'FRACTURE', 'Fracture', 'Trauma', true, true, 6),
(1, 'ABDOMINAL_PAIN', 'Abdominal Pain', 'General', true, true, 7),
(1, 'HEADACHE', 'Headache', 'General', true, true, 8),
(1, 'VOMITING', 'Vomiting', 'General', true, true, 9),
(1, 'WEAKNESS', 'Weakness', 'General', false, true, 10);
