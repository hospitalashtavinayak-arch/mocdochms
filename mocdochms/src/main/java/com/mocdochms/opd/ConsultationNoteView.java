package com.mocdochms.opd;

public record ConsultationNoteView(
		Long id,
		Long opdVisitId,
		Long patientId,
		Long doctorId,
		String noteStatus,
		String finalDiagnosis) {

	static ConsultationNoteView from(ConsultationNote note) {
		return new ConsultationNoteView(
				note.getId(),
				note.getOpdVisitId(),
				note.getPatientId(),
				note.getDoctorId(),
				note.getNoteStatus(),
				note.getFinalDiagnosis());
	}
}
