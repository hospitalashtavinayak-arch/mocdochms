package com.mocdochms.ipd;

public record PatientAdmittedEvent(Long branchId, Long admissionId, String ipdNo, Long patientId) {
}
