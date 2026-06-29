package com.mocdochms.patient;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientMergeAuditRepository extends JpaRepository<PatientMergeAudit, Long> {
}
