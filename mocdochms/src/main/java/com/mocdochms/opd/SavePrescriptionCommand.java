package com.mocdochms.opd;

import java.time.LocalDate;
import java.util.List;

public record SavePrescriptionCommand(
		Long branchId,
		Long financialYearId,
		Long opdVisitId,
		LocalDate prescriptionDate,
		String generalAdvice,
		Boolean sign,
		List<PrescriptionLineCommand> lines,
		Long savedBy) {
}
