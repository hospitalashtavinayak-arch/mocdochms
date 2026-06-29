package com.mocdochms.patient;

import java.time.LocalDate;

public record PatientView(
		Long id,
		Long branchId,
		String patientNo,
		String displayName,
		String gender,
		LocalDate dateOfBirth,
		Integer ageYears,
		String mobile,
		Long patientCategoryId,
		Long corporateId,
		String patientStatus) {

	static PatientView from(Patient patient, PatientContact contact) {
		return new PatientView(
				patient.getId(),
				patient.getBranchId(),
				patient.getPatientNo(),
				patient.getDisplayName(),
				patient.getGender(),
				patient.getDateOfBirth(),
				patient.getAgeYears(),
				contact == null ? null : contact.getMobile(),
				patient.getCurrentPatientCategoryId(),
				patient.getCurrentCorporateId(),
				patient.getPatientStatus());
	}
}
