package com.mocdochms.ipd;

import java.math.BigDecimal;
import java.util.List;

public record AdmissionDashboardView(
		AdmissionView admission,
		BigDecimal totalCharges,
		BigDecimal unbilledCharges,
		BigDecimal outstanding,
		BigDecimal advanceBalance,
		List<String> pendingClearances) {
}
