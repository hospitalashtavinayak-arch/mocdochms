package com.mocdochms.patient;

public record PatientCategoryChangedEvent(
		Long branchId,
		Long patientId,
		Long oldCategoryId,
		Long newCategoryId) {
}
