package com.mocdochms.ipd;

import java.math.BigDecimal;

public record AddDoctorRoundCommand(
		Long admissionId,
		Long doctorId,
		String roundType,
		String clinicalNote,
		String treatmentAdvice,
		Boolean chargeRequired,
		Long serviceId,
		String serviceCode,
		String serviceName,
		BigDecimal rate,
		Long createdBy) {
}
