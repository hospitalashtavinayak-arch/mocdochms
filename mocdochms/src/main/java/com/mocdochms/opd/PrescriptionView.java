package com.mocdochms.opd;

public record PrescriptionView(
		Long id,
		String prescriptionNo,
		Long opdVisitId,
		Long patientId,
		Long doctorId,
		String prescriptionStatus) {

	static PrescriptionView from(Prescription prescription) {
		return new PrescriptionView(
				prescription.getId(),
				prescription.getPrescriptionNo(),
				prescription.getOpdVisitId(),
				prescription.getPatientId(),
				prescription.getDoctorId(),
				prescription.getPrescriptionStatus());
	}
}
