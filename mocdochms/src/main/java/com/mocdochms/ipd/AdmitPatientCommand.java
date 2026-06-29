package com.mocdochms.ipd;

import java.math.BigDecimal;

public record AdmitPatientCommand(
		Long branchId,
		Long financialYearId,
		Long patientId,
		Long patientCategoryId,
		String billingMode,
		Long corporateId,
		Long corporateAgreementId,
		String admissionType,
		String admissionSource,
		Long departmentId,
		Long admittingDoctorId,
		Long treatingDoctorId,
		Long referralSourceId,
		String provisionalDiagnosis,
		String chiefComplaint,
		Boolean emergencyFlag,
		Boolean medicoLegalFlag,
		Long initialWardId,
		Long initialRoomId,
		Long initialBedId,
		BigDecimal initialAdvanceAmount,
		Long createdBy) {
}
