package com.mocdochms.billing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceivePaymentCommand(
		Long branchId,
		Long financialYearId,
		Long patientId,
		Long corporateId,
		String receiptType,
		BigDecimal amount,
		String paymentMode,
		String paymentReferenceNo,
		String bankName,
		String cardLast4,
		String upiId,
		LocalDate receiptDate,
		Long createdBy) {
}
