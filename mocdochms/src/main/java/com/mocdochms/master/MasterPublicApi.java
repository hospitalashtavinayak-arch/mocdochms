package com.mocdochms.master;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MasterPublicApi {

	Optional<DepartmentView> findDepartment(Long branchId, Long departmentId);

	Optional<DoctorView> findDoctor(Long branchId, Long doctorId);

	List<DoctorView> findDoctorsByDepartment(Long branchId, Long departmentId);

	Optional<PatientCategoryView> findPatientCategory(Long branchId, Long categoryId);

	Optional<VisitCategoryView> findVisitCategory(Long branchId, Long visitCategoryId);

	Optional<ServiceView> findService(Long branchId, Long serviceId);

	Optional<TariffPlanView> resolveTariffPlan(
			Long branchId,
			Long patientCategoryId,
			Long corporateId,
			LocalDate date);

	Optional<ServiceRateView> resolveServiceRate(
			Long branchId,
			Long tariffPlanId,
			Long serviceId,
			LocalDate serviceDate);

	Optional<VisitPolicyView> resolveVisitPolicy(
			Long branchId,
			Long visitCategoryId,
			Long patientCategoryId);

	Optional<DiscountPolicyView> resolveDiscountPolicy(
			Long branchId,
			Long patientCategoryId,
			Long serviceGroupId,
			Long serviceId,
			LocalDate billDate);

	Optional<PrintTemplateView> resolveDefaultPrintTemplate(
			Long branchId,
			String templateType);
}
