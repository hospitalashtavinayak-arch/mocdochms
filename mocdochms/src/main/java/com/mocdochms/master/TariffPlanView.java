package com.mocdochms.master;

import java.time.LocalDate;

public record TariffPlanView(
		Long id,
		Long branchId,
		String code,
		String name,
		String payerType,
		Long patientCategoryId,
		Long corporateId,
		LocalDate validFrom,
		LocalDate validTo,
		boolean active) {

	static TariffPlanView from(TariffPlan tariffPlan) {
		return new TariffPlanView(
				tariffPlan.getId(),
				tariffPlan.getBranchId(),
				tariffPlan.getTariffCode(),
				tariffPlan.getTariffName(),
				tariffPlan.getPayerType(),
				tariffPlan.getPatientCategoryId(),
				tariffPlan.getCorporateId(),
				tariffPlan.getValidFrom(),
				tariffPlan.getValidTo(),
				tariffPlan.isActive());
	}
}
