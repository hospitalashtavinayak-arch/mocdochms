package com.mocdochms.billing;

import java.time.LocalDate;

public record CreateBillCommand(
		Long branchId,
		Long financialYearId,
		String billType,
		String billCategory,
		Long patientId,
		Long opdVisitId,
		Long ipdAdmissionId,
		Long pharmacySaleId,
		Long patientCategoryId,
		Long corporateId,
		Long tariffPlanId,
		LocalDate billDate,
		Long createdBy) {
}
