package com.mocdochms.patient;

import java.time.LocalDate;
import java.util.List;

public record RegisterPatientCommand(
		Long branchId,
		Long financialYearId,
		String title,
		String firstName,
		String middleName,
		String lastName,
		String gender,
		LocalDate dateOfBirth,
		Integer ageYears,
		Integer ageMonths,
		Integer ageDays,
		String mobile,
		String alternateMobile,
		String email,
		String addressLine1,
		String addressLine2,
		String city,
		String district,
		String state,
		String pincode,
		Long patientCategoryId,
		Long corporateId,
		List<PatientIdentifierCommand> identifiers,
		EmergencyContactCommand emergencyContact,
		Long createdBy) {
}
