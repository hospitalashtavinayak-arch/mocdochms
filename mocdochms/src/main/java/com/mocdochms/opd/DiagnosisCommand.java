package com.mocdochms.opd;

public record DiagnosisCommand(
		String diagnosisType,
		String diagnosisText,
		String icdCode,
		Boolean primaryDiagnosis,
		Long createdBy) {
}
