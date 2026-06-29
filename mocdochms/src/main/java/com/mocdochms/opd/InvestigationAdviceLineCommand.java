package com.mocdochms.opd;

public record InvestigationAdviceLineCommand(
		String investigationType,
		Long serviceId,
		String serviceCode,
		String serviceName,
		String priority,
		String notes,
		Long createdBy) {
}
