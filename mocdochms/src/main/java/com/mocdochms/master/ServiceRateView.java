package com.mocdochms.master;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ServiceRateView(
		Long id,
		Long branchId,
		Long tariffPlanId,
		Long serviceId,
		BigDecimal rate,
		BigDecimal emergencyRate,
		BigDecimal nightRate,
		LocalDate effectiveFrom,
		LocalDate effectiveTo,
		boolean approvalRequired,
		boolean active) {

	static ServiceRateView from(ServiceRate serviceRate) {
		return new ServiceRateView(
				serviceRate.getId(),
				serviceRate.getBranchId(),
				serviceRate.getTariffPlanId(),
				serviceRate.getServiceId(),
				serviceRate.getRate(),
				serviceRate.getEmergencyRate(),
				serviceRate.getNightRate(),
				serviceRate.getEffectiveFrom(),
				serviceRate.getEffectiveTo(),
				serviceRate.isApprovalRequired(),
				serviceRate.isActive());
	}
}
