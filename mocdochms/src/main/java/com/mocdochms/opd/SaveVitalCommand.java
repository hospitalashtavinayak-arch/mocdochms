package com.mocdochms.opd;

import java.math.BigDecimal;
import java.time.Instant;

public record SaveVitalCommand(
		Long opdVisitId,
		BigDecimal heightCm,
		BigDecimal weightKg,
		BigDecimal temperatureC,
		Integer pulsePerMin,
		Integer respiratoryRate,
		Integer systolicBp,
		Integer diastolicBp,
		BigDecimal spo2Percent,
		BigDecimal bloodSugarRandom,
		Integer painScore,
		Instant recordedAt,
		Long recordedBy) {
}
