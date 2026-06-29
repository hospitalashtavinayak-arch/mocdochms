package com.mocdochms.ipd;

import java.math.BigDecimal;

public record AddIpdChargeCommand(
		Long branchId,
		Long admissionId,
		Long patientId,
		String sourceModule,
		String sourceEntityName,
		Long sourceEntityId,
		Long serviceId,
		String serviceCode,
		String serviceName,
		Long doctorId,
		Long departmentId,
		BigDecimal quantity,
		BigDecimal rate,
		BigDecimal discountAmount,
		BigDecimal taxAmount,
		String remarks,
		Long createdBy) {
}
