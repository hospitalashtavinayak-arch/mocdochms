package com.mocdochms.opd;

public record ComplaintCommand(
		Long complaintId,
		String complaintText,
		Integer durationValue,
		String durationUnit,
		String severity,
		String remarks,
		Long createdBy) {
}
