package com.mocdochms.master;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MasterPublicApiService implements MasterPublicApi {

	private final CorporateRepository corporateRepository;
	private final DepartmentRepository departmentRepository;
	private final DoctorRepository doctorRepository;
	private final ReferralSourceRepository referralSourceRepository;
	private final ComplaintRepository complaintRepository;
	private final PatientCategoryRepository patientCategoryRepository;
	private final VisitCategoryRepository visitCategoryRepository;
	private final ServiceMasterRepository serviceMasterRepository;
	private final TariffPlanRepository tariffPlanRepository;
	private final ServiceRateRepository serviceRateRepository;
	private final VisitPolicyRepository visitPolicyRepository;
	private final DiscountPolicyRepository discountPolicyRepository;
	private final PrintTemplateRepository printTemplateRepository;

	public MasterPublicApiService(
			CorporateRepository corporateRepository,
			DepartmentRepository departmentRepository,
			DoctorRepository doctorRepository,
			ReferralSourceRepository referralSourceRepository,
			ComplaintRepository complaintRepository,
			PatientCategoryRepository patientCategoryRepository,
			VisitCategoryRepository visitCategoryRepository,
			ServiceMasterRepository serviceMasterRepository,
			TariffPlanRepository tariffPlanRepository,
			ServiceRateRepository serviceRateRepository,
			VisitPolicyRepository visitPolicyRepository,
			DiscountPolicyRepository discountPolicyRepository,
			PrintTemplateRepository printTemplateRepository) {
		this.corporateRepository = corporateRepository;
		this.departmentRepository = departmentRepository;
		this.doctorRepository = doctorRepository;
		this.referralSourceRepository = referralSourceRepository;
		this.complaintRepository = complaintRepository;
		this.patientCategoryRepository = patientCategoryRepository;
		this.visitCategoryRepository = visitCategoryRepository;
		this.serviceMasterRepository = serviceMasterRepository;
		this.tariffPlanRepository = tariffPlanRepository;
		this.serviceRateRepository = serviceRateRepository;
		this.visitPolicyRepository = visitPolicyRepository;
		this.discountPolicyRepository = discountPolicyRepository;
		this.printTemplateRepository = printTemplateRepository;
	}

	public Optional<CorporateView> findCorporate(Long branchId, String corporateCode) {
		return corporateRepository
				.findByBranchIdAndCorporateCodeAndActiveTrueAndDeletedFalse(branchId, corporateCode)
				.map(CorporateView::from);
	}

	@Override
	public Optional<DepartmentView> findDepartment(Long branchId, Long departmentId) {
		return departmentRepository
				.findByBranchIdAndIdAndActiveTrueAndDeletedFalse(branchId, departmentId)
				.map(DepartmentView::from);
	}

	@Override
	public Optional<DoctorView> findDoctor(Long branchId, Long doctorId) {
		return doctorRepository
				.findByBranchIdAndIdAndActiveTrueAndDeletedFalse(branchId, doctorId)
				.map(DoctorView::from);
	}

	@Override
	public List<DoctorView> findDoctorsByDepartment(Long branchId, Long departmentId) {
		return doctorRepository
				.findByBranchIdAndPrimaryDepartmentIdAndActiveTrueAndDeletedFalseOrderByDisplayNameAsc(
						branchId,
						departmentId)
				.stream()
				.map(DoctorView::from)
				.toList();
	}

	public Optional<DepartmentView> findDepartmentByCode(Long branchId, String departmentCode) {
		return departmentRepository
				.findByBranchIdAndDepartmentCodeAndActiveTrueAndDeletedFalse(branchId, departmentCode)
				.map(DepartmentView::from);
	}

	public Optional<DoctorView> findDoctorByCode(Long branchId, String doctorCode) {
		return doctorRepository
				.findByBranchIdAndDoctorCodeAndActiveTrueAndDeletedFalse(branchId, doctorCode)
				.map(DoctorView::from);
	}

	public Optional<ReferralSourceView> findReferralSource(Long branchId, String referralCode) {
		return referralSourceRepository
				.findByBranchIdAndReferralCodeAndActiveTrueAndDeletedFalse(branchId, referralCode)
				.map(ReferralSourceView::from);
	}

	public List<ComplaintView> searchComplaints(Long branchId, String keyword) {
		return complaintRepository
				.findTop25ByBranchIdAndComplaintNameContainingIgnoreCaseAndActiveTrueAndDeletedFalseOrderBySortOrderAscComplaintNameAsc(
						branchId,
						keyword == null ? "" : keyword)
				.stream()
				.map(ComplaintView::from)
				.toList();
	}

	public List<ComplaintView> findComplaintsByDepartment(Long branchId, Long departmentId) {
		return complaintRepository
				.findByBranchIdAndDepartmentIdAndActiveTrueAndDeletedFalseOrderBySortOrderAscComplaintNameAsc(
						branchId,
						departmentId)
				.stream()
				.map(ComplaintView::from)
				.toList();
	}

	@Override
	public Optional<PatientCategoryView> findPatientCategory(Long branchId, Long categoryId) {
		return patientCategoryRepository
				.findByBranchIdAndIdAndActiveTrueAndDeletedFalse(branchId, categoryId)
				.map(PatientCategoryView::from);
	}

	@Override
	public Optional<VisitCategoryView> findVisitCategory(Long branchId, Long visitCategoryId) {
		return visitCategoryRepository
				.findByBranchIdAndIdAndActiveTrueAndDeletedFalse(branchId, visitCategoryId)
				.map(VisitCategoryView::from);
	}

	@Override
	public Optional<ServiceView> findService(Long branchId, Long serviceId) {
		return serviceMasterRepository
				.findByBranchIdAndIdAndActiveTrueAndDeletedFalse(branchId, serviceId)
				.map(ServiceView::from);
	}

	@Override
	public Optional<TariffPlanView> resolveTariffPlan(
			Long branchId,
			Long patientCategoryId,
			Long corporateId,
			LocalDate date) {
		return tariffPlanRepository
				.resolveTariffPlanCandidates(branchId, patientCategoryId, corporateId, date)
				.stream()
				.findFirst()
				.map(TariffPlanView::from);
	}

	@Override
	public Optional<ServiceRateView> resolveServiceRate(
			Long branchId,
			Long tariffPlanId,
			Long serviceId,
			LocalDate serviceDate) {
		return serviceRateRepository
				.resolveServiceRateCandidates(branchId, tariffPlanId, serviceId, serviceDate)
				.stream()
				.findFirst()
				.map(ServiceRateView::from);
	}

	@Override
	public Optional<VisitPolicyView> resolveVisitPolicy(
			Long branchId,
			Long visitCategoryId,
			Long patientCategoryId) {
		return visitPolicyRepository
				.resolveVisitPolicyCandidates(branchId, visitCategoryId, patientCategoryId)
				.stream()
				.findFirst()
				.map(VisitPolicyView::from);
	}

	@Override
	public Optional<DiscountPolicyView> resolveDiscountPolicy(
			Long branchId,
			Long patientCategoryId,
			Long serviceGroupId,
			Long serviceId,
			LocalDate billDate) {
		return discountPolicyRepository
				.resolveDiscountPolicyCandidates(branchId, patientCategoryId, serviceGroupId, serviceId, billDate)
				.stream()
				.findFirst()
				.map(DiscountPolicyView::from);
	}

	@Override
	public Optional<PrintTemplateView> resolveDefaultPrintTemplate(Long branchId, String templateType) {
		return printTemplateRepository
				.findFirstByBranchIdAndTemplateTypeAndDefaultTemplateTrueAndActiveTrueAndDeletedFalse(
						branchId,
						templateType)
				.map(PrintTemplateView::from);
	}
}
