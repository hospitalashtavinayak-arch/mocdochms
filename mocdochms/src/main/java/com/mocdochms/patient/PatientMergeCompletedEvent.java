package com.mocdochms.patient;

public record PatientMergeCompletedEvent(
		Long branchId,
		Long survivorPatientId,
		Long duplicatePatientId,
		Long mergeRequestId) {
}
