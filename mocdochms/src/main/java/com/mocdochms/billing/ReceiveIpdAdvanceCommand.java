package com.mocdochms.billing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiveIpdAdvanceCommand(
		Long branchId,
		Long financialYearId,
		Long patientId,
		Long ipdAdmissionId,
		BigDecimal amount,
		String paymentMode,
		String paymentReferenceNo,
		LocalDate receiptDate,
		String remarks,
		Long createdBy) {
}
