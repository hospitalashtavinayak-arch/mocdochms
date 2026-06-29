package com.mocdochms.opd;

public record InvestigationAdviceView(
		Long id,
		String adviceNo,
		Long opdVisitId,
		Long patientId,
		Long doctorId,
		String adviceStatus) {

	static InvestigationAdviceView from(InvestigationAdvice advice) {
		return new InvestigationAdviceView(
				advice.getId(),
				advice.getAdviceNo(),
				advice.getOpdVisitId(),
				advice.getPatientId(),
				advice.getDoctorId(),
				advice.getAdviceStatus());
	}
}
