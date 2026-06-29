package com.mocdochms.billing;

import java.math.BigDecimal;

public record RefundApprovedEvent(
		Long branchId,
		Long refundId,
		String refundNo,
		BigDecimal refundAmount) {
}
