package com.mocdochms.billing;

import java.math.BigDecimal;

public record DiscountRequestCommand(
		Long branchId,
		Long billId,
		String requestedDiscountType,
		BigDecimal requestedValue,
		BigDecimal requestedAmount,
		String reason,
		Long workflowInstanceId,
		Long requestedBy) {
}
