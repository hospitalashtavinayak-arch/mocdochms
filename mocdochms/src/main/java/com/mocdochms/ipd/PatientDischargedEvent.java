package com.mocdochms.ipd;

public record PatientDischargedEvent(Long branchId, Long admissionId, Long patientId) {
}
