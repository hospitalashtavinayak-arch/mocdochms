package com.mocdochms.patient;

public record RequestPatientMergeCommand(
		Long branchId,
		Long survivorPatientId,
		Long duplicatePatientId,
		Long duplicateCandidateId,
		String mergeReason,
		Long workflowInstanceId,
		Long requestedBy) {
}
