package com.mocdochms.ipd;

import java.math.BigDecimal;

public record IpdFinalBillGeneratedEvent(Long branchId, Long admissionId, Long billId, BigDecimal netAmount) {
}
