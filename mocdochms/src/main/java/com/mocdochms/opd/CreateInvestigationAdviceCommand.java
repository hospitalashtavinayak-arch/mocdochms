package com.mocdochms.opd;

import java.time.LocalDate;
import java.util.List;

public record CreateInvestigationAdviceCommand(
		Long branchId,
		Long financialYearId,
		Long opdVisitId,
		LocalDate adviceDate,
		String clinicalNote,
		List<InvestigationAdviceLineCommand> lines,
		Long createdBy) {
}
