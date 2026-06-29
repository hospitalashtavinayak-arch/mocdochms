package com.mocdochms.master;

public record VisitCategoryView(
		Long id,
		Long branchId,
		String code,
		String name,
		Integer validityDays,
		boolean chargeRequired,
		boolean registrationFeeRequired,
		boolean consultationFeeRequired,
		boolean requiresOldVisit,
		boolean requiresDoctor,
		boolean emergency,
		int queuePriority,
		boolean active) {

	static VisitCategoryView from(VisitCategory category) {
		return new VisitCategoryView(
				category.getId(),
				category.getBranchId(),
				category.getCategoryCode(),
				category.getCategoryName(),
				category.getValidityDays(),
				category.isChargeRequired(),
				category.isRegistrationFeeRequired(),
				category.isConsultationFeeRequired(),
				category.isRequiresOldVisit(),
				category.isRequiresDoctor(),
				category.isEmergencyFlag(),
				category.getQueuePriority(),
				category.isActive());
	}
}
