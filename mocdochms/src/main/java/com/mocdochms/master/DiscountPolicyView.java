package com.mocdochms.master;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DiscountPolicyView(
		Long id,
		Long branchId,
		String code,
		String name,
		Long patientCategoryId,
		Long serviceGroupId,
		Long serviceId,
		String discountType,
		BigDecimal discountValue,
		BigDecimal maxDiscountAmount,
		boolean approvalRequired,
		String workflowCode,
		LocalDate validFrom,
		LocalDate validTo,
		boolean active) {

	static DiscountPolicyView from(DiscountPolicy policy) {
		return new DiscountPolicyView(
				policy.getId(),
				policy.getBranchId(),
				policy.getPolicyCode(),
				policy.getPolicyName(),
				policy.getPatientCategoryId(),
				policy.getServiceGroupId(),
				policy.getServiceId(),
				policy.getDiscountType(),
				policy.getDiscountValue(),
				policy.getMaxDiscountAmount(),
				policy.isApprovalRequired(),
				policy.getWorkflowCode(),
				policy.getValidFrom(),
				policy.getValidTo(),
				policy.isActive());
	}
}
