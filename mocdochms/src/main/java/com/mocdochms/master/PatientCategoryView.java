package com.mocdochms.master;

public record PatientCategoryView(
		Long id,
		Long branchId,
		String code,
		String name,
		String payerType,
		boolean creditAllowed,
		boolean approvalRequired,
		boolean documentRequired,
		String defaultBillingMode,
		boolean active) {

	static PatientCategoryView from(PatientCategory category) {
		return new PatientCategoryView(
				category.getId(),
				category.getBranchId(),
				category.getCategoryCode(),
				category.getCategoryName(),
				category.getPayerType(),
				category.isCreditAllowed(),
				category.isApprovalRequired(),
				category.isDocumentRequired(),
				category.getDefaultBillingMode(),
				category.isActive());
	}
}
