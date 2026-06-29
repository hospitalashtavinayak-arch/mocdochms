package com.mocdochms.ipd;

import com.mocdochms.billing.AddBillLineCommand;
import com.mocdochms.billing.BillView;
import com.mocdochms.billing.BillingPublicApi;
import com.mocdochms.billing.CreateBillCommand;
import com.mocdochms.billing.ReceiveIpdAdvanceCommand;
import com.mocdochms.master.MasterPublicApi;
import com.mocdochms.master.ServiceRateView;
import com.mocdochms.master.ServiceView;
import com.mocdochms.master.TariffPlanView;
import com.mocdochms.numberseries.NumberGenerationRequest;
import com.mocdochms.numberseries.NumberSeriesService;
import com.mocdochms.patient.PatientPublicApi;
import com.mocdochms.patient.PatientView;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class IpdPublicApiService implements IpdPublicApi {

	private static final List<String> DEFAULT_CLEARANCES = List.of("DOCTOR", "NURSING", "PHARMACY", "LAB", "RADIOLOGY", "BILLING");

	private final AdmissionRepository admissionRepository;
	private final WardRepository wardRepository;
	private final RoomRepository roomRepository;
	private final BedRepository bedRepository;
	private final BedAllocationRepository bedAllocationRepository;
	private final BedTransferRepository bedTransferRepository;
	private final IpdChargeRepository ipdChargeRepository;
	private final DoctorRoundRepository doctorRoundRepository;
	private final NursingNoteRepository nursingNoteRepository;
	private final DischargeRequestRepository dischargeRequestRepository;
	private final DischargeSummaryRepository dischargeSummaryRepository;
	private final DischargeClearanceRepository dischargeClearanceRepository;
	private final IpdFinalBillRepository ipdFinalBillRepository;
	private final PatientPublicApi patientPublicApi;
	private final MasterPublicApi masterPublicApi;
	private final BillingPublicApi billingPublicApi;
	private final NumberSeriesService numberSeriesService;
	private final ApplicationEventPublisher eventPublisher;

	public IpdPublicApiService(
			AdmissionRepository admissionRepository,
			WardRepository wardRepository,
			RoomRepository roomRepository,
			BedRepository bedRepository,
			BedAllocationRepository bedAllocationRepository,
			BedTransferRepository bedTransferRepository,
			IpdChargeRepository ipdChargeRepository,
			DoctorRoundRepository doctorRoundRepository,
			NursingNoteRepository nursingNoteRepository,
			DischargeRequestRepository dischargeRequestRepository,
			DischargeSummaryRepository dischargeSummaryRepository,
			DischargeClearanceRepository dischargeClearanceRepository,
			IpdFinalBillRepository ipdFinalBillRepository,
			PatientPublicApi patientPublicApi,
			MasterPublicApi masterPublicApi,
			BillingPublicApi billingPublicApi,
			NumberSeriesService numberSeriesService,
			ApplicationEventPublisher eventPublisher) {
		this.admissionRepository = admissionRepository;
		this.wardRepository = wardRepository;
		this.roomRepository = roomRepository;
		this.bedRepository = bedRepository;
		this.bedAllocationRepository = bedAllocationRepository;
		this.bedTransferRepository = bedTransferRepository;
		this.ipdChargeRepository = ipdChargeRepository;
		this.doctorRoundRepository = doctorRoundRepository;
		this.nursingNoteRepository = nursingNoteRepository;
		this.dischargeRequestRepository = dischargeRequestRepository;
		this.dischargeSummaryRepository = dischargeSummaryRepository;
		this.dischargeClearanceRepository = dischargeClearanceRepository;
		this.ipdFinalBillRepository = ipdFinalBillRepository;
		this.patientPublicApi = patientPublicApi;
		this.masterPublicApi = masterPublicApi;
		this.billingPublicApi = billingPublicApi;
		this.numberSeriesService = numberSeriesService;
		this.eventPublisher = eventPublisher;
	}

	@Override
	public AdmissionView admitPatient(AdmitPatientCommand command) {
		PatientView patient = validatePatient(command.patientId());
		requireActiveDoctorAndDepartment(command.branchId(), command.admittingDoctorId(), command.departmentId());
		Long patientCategoryId = command.patientCategoryId() == null ? patient.patientCategoryId() : command.patientCategoryId();
		Admission admission = Admission.create(new AdmitPatientCommand(
				command.branchId(),
				command.financialYearId(),
				command.patientId(),
				patientCategoryId,
				command.billingMode(),
				command.corporateId() == null ? patient.corporateId() : command.corporateId(),
				command.corporateAgreementId(),
				command.admissionType(),
				command.admissionSource(),
				command.departmentId(),
				command.admittingDoctorId(),
				command.treatingDoctorId(),
				command.referralSourceId(),
				command.provisionalDiagnosis(),
				command.chiefComplaint(),
				command.emergencyFlag(),
				command.medicoLegalFlag(),
				command.initialWardId(),
				command.initialRoomId(),
				command.initialBedId(),
				command.initialAdvanceAmount(),
				command.createdBy()), "IPD-DRAFT");
		admission = admissionRepository.save(admission);
		admission.ipdNo = generateNumber(command.branchId(), "IPD_ADMISSION", "IPD", "ipd.admission", admission.id, command.departmentId(), command.createdBy());
		admission = admissionRepository.save(admission);
		if (command.initialBedId() != null) {
			allocateBed(new AllocateBedCommand(admission.id, command.initialWardId(), command.initialRoomId(), command.initialBedId(), "INITIAL_ALLOCATION", command.createdBy()));
			admission = findAdmission(admission.id);
		}
		if (command.initialAdvanceAmount() != null && command.initialAdvanceAmount().signum() > 0) {
			billingPublicApi.receiveIpdAdvance(new ReceiveIpdAdvanceCommand(
					admission.branchId,
					admission.financialYearId,
					admission.patientId,
					admission.id,
					command.initialAdvanceAmount(),
					"CASH",
					null,
					LocalDate.now(),
					"Initial IPD advance",
					command.createdBy()));
		}
		createDefaultClearanceRows(admission);
		eventPublisher.publishEvent(new PatientAdmittedEvent(admission.branchId, admission.id, admission.ipdNo, admission.patientId));
		return AdmissionView.from(admission);
	}

	@Override
	public BedAllocationView allocateBed(AllocateBedCommand command) {
		Admission admission = findAdmission(command.admissionId());
		Bed bed = requireAvailableBed(admission.branchId, command.bedId());
		wardRepository.findByIdAndBranchIdAndActiveTrueAndDeletedFalse(command.wardId(), admission.branchId)
				.orElseThrow(() -> new IllegalArgumentException("Ward not found or inactive"));
		if (command.roomId() != null) {
			roomRepository.findByIdAndBranchIdAndActiveTrueAndDeletedFalse(command.roomId(), admission.branchId)
					.orElseThrow(() -> new IllegalArgumentException("Room not found or inactive"));
		}
		BedAllocation allocation = new BedAllocation();
		allocation.branchId = admission.branchId;
		allocation.admissionId = admission.id;
		allocation.patientId = admission.patientId;
		allocation.wardId = command.wardId();
		allocation.roomId = command.roomId();
		allocation.bedId = command.bedId();
		allocation.allocationReason = command.reason();
		allocation.createdBy = command.createdBy();
		allocation = bedAllocationRepository.save(allocation);
		bed.occupy();
		bedRepository.save(bed);
		admission.attachBed(command.wardId(), command.roomId(), command.bedId());
		admissionRepository.save(admission);
		eventPublisher.publishEvent(new BedAllocatedEvent(admission.branchId, admission.id, bed.id));
		return BedAllocationView.from(allocation);
	}

	@Override
	public BedTransferView transferBed(TransferBedCommand command) {
		Admission admission = findAdmission(command.admissionId());
		BedAllocation currentAllocation = bedAllocationRepository.findByAdmissionIdAndAllocationStatusAndDeletedFalse(admission.id, "ACTIVE")
				.orElseThrow(() -> new IllegalStateException("No active bed allocation found"));
		Bed newBed = requireAvailableBed(admission.branchId, command.toBedId());
		currentAllocation.close("TRANSFERRED", command.createdBy());
		bedAllocationRepository.save(currentAllocation);
		bedRepository.findById(currentAllocation.bedId).ifPresent(oldBed -> {
			oldBed.releaseToHousekeeping();
			bedRepository.save(oldBed);
		});
		BedTransfer transfer = new BedTransfer();
		transfer.branchId = admission.branchId;
		transfer.admissionId = admission.id;
		transfer.patientId = admission.patientId;
		transfer.fromWardId = admission.currentWardId;
		transfer.fromRoomId = admission.currentRoomId;
		transfer.fromBedId = admission.currentBedId;
		transfer.toWardId = command.toWardId();
		transfer.toRoomId = command.toRoomId();
		transfer.toBedId = command.toBedId();
		transfer.transferReason = command.transferReason();
		transfer.createdBy = command.createdBy();
		transfer = bedTransferRepository.save(transfer);
		newBed.occupy();
		bedRepository.save(newBed);
		BedAllocation allocation = new BedAllocation();
		allocation.branchId = admission.branchId;
		allocation.admissionId = admission.id;
		allocation.patientId = admission.patientId;
		allocation.wardId = command.toWardId();
		allocation.roomId = command.toRoomId();
		allocation.bedId = command.toBedId();
		allocation.allocationReason = command.transferReason();
		allocation.createdBy = command.createdBy();
		bedAllocationRepository.save(allocation);
		admission.attachBed(command.toWardId(), command.toRoomId(), command.toBedId());
		admissionRepository.save(admission);
		return BedTransferView.from(transfer);
	}

	@Override
	public IpdChargeView addManualCharge(AddIpdChargeCommand command) {
		Admission admission = findAdmission(command.admissionId());
		if (!StringUtils.hasText(command.serviceName())) {
			throw new IllegalArgumentException("Service name is required");
		}
		IpdCharge charge = IpdCharge.from(command, admission);
		charge = ipdChargeRepository.save(charge);
		admission.markUnderTreatment();
		admissionRepository.save(admission);
		eventPublisher.publishEvent(new IpdChargeAddedEvent(charge.branchId, charge.admissionId, charge.id, charge.netAmount));
		return IpdChargeView.from(charge);
	}

	@Override
	public IpdChargeView addDoctorRoundCharge(AddDoctorRoundCommand command) {
		Admission admission = findAdmission(command.admissionId());
		DoctorRound round = new DoctorRound();
		round.branchId = admission.branchId;
		round.admissionId = admission.id;
		round.patientId = admission.patientId;
		round.doctorId = command.doctorId();
		round.roundType = command.roundType() == null ? "ROUTINE" : command.roundType();
		round.clinicalNote = command.clinicalNote();
		round.treatmentAdvice = command.treatmentAdvice();
		round.chargeRequired = !Boolean.FALSE.equals(command.chargeRequired());
		round.createdBy = command.createdBy();
		round = doctorRoundRepository.save(round);
		if (!round.chargeRequired) {
			return null;
		}
		IpdChargeView view = addManualCharge(new AddIpdChargeCommand(
				admission.branchId,
				admission.id,
				admission.patientId,
				"DOCTOR_ROUND",
				"ipd_doctor_visit",
				round.id,
				command.serviceId(),
				command.serviceCode(),
				command.serviceName() == null ? "Doctor round charge" : command.serviceName(),
				command.doctorId(),
				admission.departmentId,
				BigDecimal.ONE,
				command.rate() == null ? BigDecimal.ZERO : command.rate(),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				null,
				command.createdBy()));
		round.ipdChargeId = view.id();
		doctorRoundRepository.save(round);
		return view;
	}

	@Override
	public void saveNursingNote(SaveNursingNoteCommand command) {
		Admission admission = findAdmission(command.admissionId());
		NursingNote note = new NursingNote();
		note.branchId = admission.branchId;
		note.admissionId = admission.id;
		note.patientId = admission.patientId;
		note.noteType = command.noteType() == null ? "GENERAL" : command.noteType();
		note.noteText = command.noteText();
		note.recordedBy = command.recordedBy();
		note.createdBy = command.createdBy();
		nursingNoteRepository.save(note);
	}

	@Override
	public void generateDailyBedCharges(Long admissionId) {
		Admission admission = findAdmission(admissionId);
		BedAllocation allocation = bedAllocationRepository.findByAdmissionIdAndAllocationStatusAndDeletedFalse(admission.id, "ACTIVE")
				.orElseThrow(() -> new IllegalStateException("No active bed allocation found"));
		Bed bed = bedRepository.findById(allocation.bedId).orElseThrow(() -> new IllegalArgumentException("Bed not found"));
		LocalDate chargeDate = LocalDate.now();
		if (ipdChargeRepository.existsByAdmissionIdAndSourceModuleAndSourceEntityIdAndChargeDateAndChargeStatusNotAndDeletedFalse(
				admission.id, "BED", bed.id, chargeDate, "CANCELLED")) {
			return;
		}
		Optional<TariffPlanView> tariffPlan = masterPublicApi.resolveTariffPlan(admission.branchId, admission.patientCategoryId, admission.corporateId, chargeDate);
		Optional<ServiceView> service = bed.serviceId == null ? Optional.empty() : masterPublicApi.findService(admission.branchId, bed.serviceId);
		Optional<ServiceRateView> rate = tariffPlan.isEmpty() || bed.serviceId == null
				? Optional.empty()
				: masterPublicApi.resolveServiceRate(admission.branchId, tariffPlan.get().id(), bed.serviceId, chargeDate);
		addManualCharge(new AddIpdChargeCommand(
				admission.branchId,
				admission.id,
				admission.patientId,
					"BED",
					"ipd_bed_allocation",
				bed.id,
				bed.serviceId,
				service.map(ServiceView::code).orElse(null),
				service.map(ServiceView::name).orElse("Daily bed charge"),
				null,
				admission.departmentId,
				BigDecimal.ONE,
				rate.map(ServiceRateView::rate).orElse(BigDecimal.ZERO),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				"Auto-generated daily bed charge",
				null));
	}

	@Override
	public BillView generateInterimBill(Long admissionId) {
		Admission admission = findAdmission(admissionId);
		BillView bill = createIpdBill(admission, "INTERIM");
		admission.markInterimBillGenerated();
		admissionRepository.save(admission);
		return bill;
	}

	@Override
	public DischargeRequestView requestDischarge(RequestDischargeCommand command) {
		Admission admission = findAdmission(command.admissionId());
		DischargeRequest request = new DischargeRequest();
		request.branchId = admission.branchId;
		request.admissionId = admission.id;
		request.patientId = admission.patientId;
		request.dischargeType = command.dischargeType();
		request.reason = command.reason();
		request.workflowInstanceId = command.workflowInstanceId();
		request.requestedBy = command.requestedBy();
		request = dischargeRequestRepository.save(request);
		admission.markDischargeRequested();
		admissionRepository.save(admission);
		return DischargeRequestView.from(request);
	}

	@Override
	public DischargeSummaryView saveDischargeSummary(SaveDischargeSummaryCommand command) {
		Admission admission = findAdmission(command.admissionId());
		DischargeSummary summary = dischargeSummaryRepository.findByAdmissionIdAndDeletedFalse(admission.id).orElseGet(DischargeSummary::new);
		summary.ensureEditable();
		summary.branchId = admission.branchId;
		summary.admissionId = admission.id;
		summary.patientId = admission.patientId;
		summary.treatingDoctorId = command.treatingDoctorId();
		summary.admissionDiagnosis = command.admissionDiagnosis();
		summary.finalDiagnosis = command.finalDiagnosis();
		summary.hospitalCourse = command.hospitalCourse();
		summary.proceduresDone = command.proceduresDone();
		summary.investigationsSummary = command.investigationsSummary();
		summary.conditionOnDischarge = command.conditionOnDischarge();
		summary.dischargeAdvice = command.dischargeAdvice();
		summary.followUpAdvice = command.followUpAdvice();
		summary.dischargeMedication = command.dischargeMedication();
		summary.updatedBy = command.savedBy();
		if (Boolean.TRUE.equals(command.sign())) {
			summary.sign(command.savedBy());
			admission.markSummaryPrepared();
			admissionRepository.save(admission);
		}
		return DischargeSummaryView.from(dischargeSummaryRepository.save(summary));
	}

	@Override
	public BillView generateFinalBill(Long admissionId) {
		Admission admission = findAdmission(admissionId);
		generateDailyBedCharges(admissionId);
		bedAllocationRepository.findByAdmissionIdAndAllocationStatusAndDeletedFalse(admission.id, "ACTIVE").ifPresent(allocation -> {
			allocation.close("RELEASED", null);
			bedAllocationRepository.save(allocation);
			bedRepository.findById(allocation.bedId).ifPresent(bed -> {
				bed.releaseToHousekeeping();
				bedRepository.save(bed);
			});
		});
		BillView bill = createIpdBill(admission, "FINAL");
		IpdFinalBill finalBill = new IpdFinalBill();
		finalBill.branchId = admission.branchId;
		finalBill.admissionId = admission.id;
		finalBill.patientId = admission.patientId;
		finalBill.billId = bill.id();
		finalBill.grossAmount = bill.grossAmount();
		finalBill.netAmount = bill.netAmount();
		finalBill.advanceAdjusted = bill.advanceAdjusted();
		finalBill.dueAmount = bill.dueAmount();
		ipdFinalBillRepository.save(finalBill);
		admission.markFinalBillGenerated();
		admissionRepository.save(admission);
		eventPublisher.publishEvent(new IpdFinalBillGeneratedEvent(admission.branchId, admission.id, bill.id(), bill.netAmount()));
		return bill;
	}

	@Override
	public void markDischarged(Long admissionId) {
		Admission admission = findAdmission(admissionId);
		List<String> pending = pendingClearances(admission.id);
		if (!pending.isEmpty()) {
			throw new IllegalStateException("Discharge clearance pending: " + pending);
		}
		if (!"FINAL_BILL_GENERATED".equals(admission.billingStatus) && !"CLOSED".equals(admission.billingStatus)) {
			throw new IllegalStateException("Final bill must be generated before discharge");
		}
		admission.markDischarged(null);
		admissionRepository.save(admission);
		eventPublisher.publishEvent(new PatientDischargedEvent(admission.branchId, admission.id, admission.patientId));
	}

	@Override
	@Transactional(readOnly = true)
	public AdmissionDashboardView getAdmissionDashboard(Long admissionId) {
		Admission admission = findAdmission(admissionId);
		return new AdmissionDashboardView(
				AdmissionView.from(admission),
				ipdChargeRepository.sumCharges(admission.id),
				ipdChargeRepository.sumUnbilledCharges(admission.id),
				billingPublicApi.getIpdCurrentOutstanding(admission.id),
				billingPublicApi.getIpdAdvanceBalance(admission.id),
				pendingClearances(admission.id));
	}

	private BillView createIpdBill(Admission admission, String billCategory) {
		List<IpdCharge> charges = ipdChargeRepository.findByAdmissionIdAndChargeStatusAndDeletedFalseOrderByChargeDateAscChargeTimeAsc(admission.id, "UNBILLED");
		if (charges.isEmpty()) {
			throw new IllegalStateException("No unbilled IPD charges found");
		}
		Optional<TariffPlanView> tariffPlan = masterPublicApi.resolveTariffPlan(admission.branchId, admission.patientCategoryId, admission.corporateId, LocalDate.now());
		BillView bill = billingPublicApi.createDraftBill(new CreateBillCommand(
				admission.branchId,
				admission.financialYearId,
				"IPD",
				billCategory,
				admission.patientId,
				null,
				admission.id,
				null,
				admission.patientCategoryId,
				admission.corporateId,
				tariffPlan.map(TariffPlanView::id).orElse(null),
				LocalDate.now(),
				null));
		for (IpdCharge charge : charges) {
			bill = billingPublicApi.addBillLine(new AddBillLineCommand(
					bill.id(),
					"IPD",
					charge.sourceEntityName,
					charge.id,
					charge.serviceId,
					charge.serviceCode,
					charge.serviceName,
					charge.doctorId,
					charge.departmentId,
					charge.quantity,
					charge.rate,
					BigDecimal.ZERO,
					BigDecimal.ZERO,
					charge.createdBy));
			charge.markBilled(bill.id());
			ipdChargeRepository.save(charge);
		}
		return billingPublicApi.finalizeBill(bill.id());
	}

	private void createDefaultClearanceRows(Admission admission) {
		for (String type : DEFAULT_CLEARANCES) {
			DischargeClearance clearance = new DischargeClearance();
			clearance.branchId = admission.branchId;
			clearance.admissionId = admission.id;
			clearance.clearanceType = type;
			clearance.createdBy = admission.createdBy;
			dischargeClearanceRepository.save(clearance);
		}
	}

	private List<String> pendingClearances(Long admissionId) {
		return dischargeClearanceRepository.findByAdmissionId(admissionId).stream()
				.filter(clearance -> !"CLEARED".equals(clearance.clearanceStatus) && !"NOT_REQUIRED".equals(clearance.clearanceStatus))
				.map(clearance -> clearance.clearanceType)
				.toList();
	}

	private PatientView validatePatient(Long patientId) {
		PatientView patient = patientPublicApi.findById(patientId)
				.orElseThrow(() -> new IllegalArgumentException("Patient not found"));
		if ("MERGED".equals(patient.patientStatus()) || "BLOCKED".equals(patient.patientStatus())) {
			throw new IllegalStateException("This patient cannot be admitted");
		}
		return patient;
	}

	private void requireActiveDoctorAndDepartment(Long branchId, Long doctorId, Long departmentId) {
		masterPublicApi.findDoctor(branchId, doctorId).orElseThrow(() -> new IllegalArgumentException("Doctor not found or inactive"));
		masterPublicApi.findDepartment(branchId, departmentId).orElseThrow(() -> new IllegalArgumentException("Department not found or inactive"));
	}

	private Bed requireAvailableBed(Long branchId, Long bedId) {
		Bed bed = bedRepository.findByIdAndBranchIdAndActiveTrueAndDeletedFalse(bedId, branchId)
				.orElseThrow(() -> new IllegalArgumentException("Bed not found or inactive"));
		if (!"AVAILABLE".equals(bed.bedStatus) || bedAllocationRepository.existsByBedIdAndAllocationStatusAndDeletedFalse(bedId, "ACTIVE")) {
			throw new IllegalStateException("Bed is not available");
		}
		return bed;
	}

	private Admission findAdmission(Long admissionId) {
		return admissionRepository.findByIdAndDeletedFalse(admissionId)
				.orElseThrow(() -> new IllegalArgumentException("IPD admission not found"));
	}

	private String generateNumber(Long branchId, String documentType, String moduleCode, String referenceTable, Long referenceId, Long departmentId, Long userId) {
		return numberSeriesService.assignFinalNumber(new NumberGenerationRequest(
				branchId,
				documentType,
				moduleCode,
				referenceTable,
				referenceId,
				null,
				branchId,
				departmentId,
				null,
				null,
				userId,
				null,
				null)).generatedNumber();
	}
}
