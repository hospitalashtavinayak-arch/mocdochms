package com.mocdochms.ipd;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IpdChargeView(
		Long id,
		Long admissionId,
		String sourceModule,
		String serviceName,
		BigDecimal quantity,
		BigDecimal rate,
		BigDecimal netAmount,
		LocalDate chargeDate,
		String chargeStatus) {

	static IpdChargeView from(IpdCharge charge) {
		return new IpdChargeView(
				charge.id,
				charge.admissionId,
				charge.sourceModule,
				charge.serviceName,
				charge.quantity,
				charge.rate,
				charge.netAmount,
				charge.chargeDate,
				charge.chargeStatus);
	}
}
