package com.mocdochms.billing;

public record BillCancellationCommand(
		Long branchId,
		Long billId,
		String cancellationReason,
		Long workflowInstanceId,
		Long requestedBy) {
}
