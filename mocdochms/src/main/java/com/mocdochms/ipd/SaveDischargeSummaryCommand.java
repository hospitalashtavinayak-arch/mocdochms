package com.mocdochms.ipd;

public record SaveDischargeSummaryCommand(
		Long admissionId,
		Long treatingDoctorId,
		String admissionDiagnosis,
		String finalDiagnosis,
		String hospitalCourse,
		String proceduresDone,
		String investigationsSummary,
		String conditionOnDischarge,
		String dischargeAdvice,
		String followUpAdvice,
		String dischargeMedication,
		Boolean sign,
		Long savedBy) {
}
