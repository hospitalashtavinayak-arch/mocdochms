package com.mocdochms.billing;

import java.math.BigDecimal;

public record ReceiptCreatedEvent(
		Long branchId,
		Long receiptId,
		String receiptNo,
		BigDecimal amount,
		String paymentMode) {
}
