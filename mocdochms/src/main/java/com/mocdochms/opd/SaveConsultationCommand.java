package com.mocdochms.opd;

import java.time.LocalDate;
import java.util.List;

public record SaveConsultationCommand(
		Long opdVisitId,
		String chiefComplaint,
		String historyOfPresentIllness,
		String pastHistory,
		String familyHistory,
		String personalHistory,
		String examinationFindings,
		String provisionalDiagnosis,
		String finalDiagnosis,
		String treatmentPlan,
		String doctorAdvice,
		Boolean followUpRequired,
		Integer followUpAfterDays,
		LocalDate followUpDate,
		Boolean sign,
		List<DiagnosisCommand> diagnoses,
		Long savedBy) {
}
