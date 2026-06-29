package com.mocdochms.billing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiptView(
		Long id,
		Long branchId,
		String receiptNo,
		Long patientId,
		LocalDate receiptDate,
		String receiptType,
		BigDecimal amount,
		String paymentMode,
		String receiptStatus) {

	static ReceiptView from(Receipt receipt) {
		return new ReceiptView(
				receipt.getId(),
				receipt.getBranchId(),
				receipt.getReceiptNo(),
				receipt.getPatientId(),
				receipt.getReceiptDate(),
				receipt.getReceiptType(),
				receipt.getAmount(),
				receipt.getPaymentMode(),
				receipt.getReceiptStatus());
	}
}
