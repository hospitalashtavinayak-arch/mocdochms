package com.mocdochms.opd;

public record OpdBillCreatedEvent(
		Long branchId,
		Long opdVisitId,
		Long billId,
		String billNo) {
}
