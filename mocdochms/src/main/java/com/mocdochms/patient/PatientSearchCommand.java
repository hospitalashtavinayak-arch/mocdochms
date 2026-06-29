package com.mocdochms.patient;

public record PatientSearchCommand(
		Long branchId,
		String patientNo,
		String name,
		String mobile,
		String identifierType,
		String identifierValue) {
}
