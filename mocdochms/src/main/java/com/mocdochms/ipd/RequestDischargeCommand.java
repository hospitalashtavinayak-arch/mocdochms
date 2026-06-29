package com.mocdochms.ipd;

public record RequestDischargeCommand(
		Long admissionId,
		String dischargeType,
		String reason,
		Long workflowInstanceId,
		Long requestedBy) {
}
