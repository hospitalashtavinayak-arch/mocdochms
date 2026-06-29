package com.mocdochms.ipd;

import java.math.BigDecimal;

public record IpdChargeAddedEvent(Long branchId, Long admissionId, Long chargeId, BigDecimal netAmount) {
}
