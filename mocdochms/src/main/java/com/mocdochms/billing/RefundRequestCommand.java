package com.mocdochms.billing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RefundRequestCommand(
		Long branchId,
		Long financialYearId,
		Long patientId,
		Long billId,
		Long receiptId,
		Long patientAdvanceId,
		BigDecimal refundAmount,
		String refundMode,
		String reason,
		Long workflowInstanceId,
		LocalDate refundDate,
		Long requestedBy) {
}
