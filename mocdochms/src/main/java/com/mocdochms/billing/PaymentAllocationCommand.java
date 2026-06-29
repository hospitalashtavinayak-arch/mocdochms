package com.mocdochms.billing;

import java.math.BigDecimal;

public record PaymentAllocationCommand(Long billId, BigDecimal allocatedAmount, Long createdBy) {
}
