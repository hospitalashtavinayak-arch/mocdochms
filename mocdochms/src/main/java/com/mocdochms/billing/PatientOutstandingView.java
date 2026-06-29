package com.mocdochms.billing;

import java.math.BigDecimal;

public record PatientOutstandingView(Long patientId, BigDecimal totalDueAmount) {
}
