package com.mocdochms.billing;

import java.math.BigDecimal;

public record BillFinalizedEvent(
		Long branchId,
		Long billId,
		String billNo,
		BigDecimal netAmount,
		Long patientId) {
}
