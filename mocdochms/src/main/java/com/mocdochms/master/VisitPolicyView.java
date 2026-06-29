package com.mocdochms.master;

public record VisitPolicyView(
		Long id,
		Long branchId,
		Long visitCategoryId,
		Long patientCategoryId,
		boolean sameDoctorRequired,
		boolean sameDepartmentRequired,
		boolean allowMultipleSameDay,
		boolean autoCreateBill,
		boolean autoGenerateToken,
		Long registrationServiceId,
		Long consultationServiceId,
		boolean active) {

	static VisitPolicyView from(VisitPolicy policy) {
		return new VisitPolicyView(
				policy.getId(),
				policy.getBranchId(),
				policy.getVisitCategoryId(),
				policy.getPatientCategoryId(),
				policy.isSameDoctorRequired(),
				policy.isSameDepartmentRequired(),
				policy.isAllowMultipleSameDay(),
				policy.isAutoCreateBill(),
				policy.isAutoGenerateToken(),
				policy.getRegistrationServiceId(),
				policy.getConsultationServiceId(),
				policy.isActive());
	}
}
