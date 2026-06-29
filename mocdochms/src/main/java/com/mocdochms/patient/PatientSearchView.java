package com.mocdochms.patient;

public record PatientSearchView(
		Long id,
		String patientNo,
		String displayName,
		String gender,
		Integer ageYears,
		String mobile,
		String patientStatus) {
}
