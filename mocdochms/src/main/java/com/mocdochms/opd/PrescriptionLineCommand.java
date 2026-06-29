package com.mocdochms.opd;

import java.math.BigDecimal;

public record PrescriptionLineCommand(
		Long itemId,
		String medicineName,
		String medicineType,
		String strength,
		String dosage,
		String frequency,
		String route,
		Integer durationDays,
		BigDecimal quantity,
		String beforeAfterFood,
		String instruction,
		Integer sortOrder,
		Long createdBy) {
}
