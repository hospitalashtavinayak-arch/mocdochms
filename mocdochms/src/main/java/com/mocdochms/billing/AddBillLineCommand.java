package com.mocdochms.billing;

import java.math.BigDecimal;

public record AddBillLineCommand(
		Long billId,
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
		BigDecimal discountPercent,
		BigDecimal taxPercent,
		Long createdBy) {
}
