package com.mocdochms.ipd;

public record SaveNursingNoteCommand(
		Long admissionId,
		String noteType,
		String noteText,
		Long recordedBy,
		Long createdBy) {
}
