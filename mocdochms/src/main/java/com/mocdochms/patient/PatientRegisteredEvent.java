package com.mocdochms.patient;

public record PatientRegisteredEvent(
		Long branchId,
		Long patientId,
		String patientNo,
		String displayName) {
}
