package com.mocdochms.opd;

import com.mocdochms.billing.AddBillLineCommand;
import com.mocdochms.billing.BillView;
import com.mocdochms.billing.BillingPublicApi;
import com.mocdochms.billing.CreateBillCommand;
import com.mocdochms.master.MasterPublicApi;
import com.mocdochms.master.ServiceRateView;
import com.mocdochms.master.ServiceView;
import com.mocdochms.master.TariffPlanView;
import com.mocdochms.master.VisitCategoryView;
import com.mocdochms.master.VisitPolicyView;
import com.mocdochms.numberseries.NumberGenerationRequest;
import com.mocdochms.numberseries.NumberSeriesService;
import com.mocdochms.patient.PatientPublicApi;
import com.mocdochms.patient.PatientView;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class OpdPublicApiService implements OpdPublicApi {

	private final AppointmentRepository appointmentRepository;
	private final OpdVisitRepository opdVisitRepository;
	private final OpdQueueRepository opdQueueRepository;
	private final OpdVisitComplaintRepository complaintRepository;
	private final VitalRepository vitalRepository;
	private final ConsultationNoteRepository consultationNoteRepository;
	private final DiagnosisRepository diagnosisRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final PrescriptionLineRepository prescriptionLineRepository;
	private final InvestigationAdviceRepository investigationAdviceRepository;
	private final InvestigationAdviceLineRepository investigationAdviceLineRepository;
	private final PatientPublicApi patientPublicApi;
	private final MasterPublicApi masterPublicApi;
	private final BillingPublicApi billingPublicApi;
	private final NumberSeriesService numberSeriesService;

	public OpdPublicApiService(
			AppointmentRepository appointmentRepository,
			OpdVisitRepository opdVisitRepository,
			OpdQueueRepository opdQueueRepository,
			OpdVisitComplaintRepository complaintRepository,
			VitalRepository vitalRepository,
			ConsultationNoteRepository consultationNoteRepository,
			DiagnosisRepository diagnosisRepository,
			PrescriptionRepository prescriptionRepository,
			PrescriptionLineRepository prescriptionLineRepository,
			InvestigationAdviceRepository investigationAdviceRepository,
			InvestigationAdviceLineRepository investigationAdviceLineRepository,
			PatientPublicApi patientPublicApi,
			MasterPublicApi masterPublicApi,
			BillingPublicApi billingPublicApi,
			NumberSeriesService numberSeriesService) {
		this.appointmentRepository = appointmentRepository;
		this.opdVisitRepository = opdVisitRepository;
		this.opdQueueRepository = opdQueueRepository;
		this.complaintRepository = complaintRepository;
		this.vitalRepository = vitalRepository;
		this.consultationNoteRepository = consultationNoteRepository;
		this.diagnosisRepository = diagnosisRepository;
		this.prescriptionRepository = prescriptionRepository;
		this.prescriptionLineRepository = prescriptionLineRepository;
		this.investigationAdviceRepository = investigationAdviceRepository;
		this.investigationAdviceLineRepository = investigationAdviceLineRepository;
		this.patientPublicApi = patientPublicApi;
		this.masterPublicApi = masterPublicApi;
		this.billingPublicApi = billingPublicApi;
		this.numberSeriesService = numberSeriesService;
	}

	@Override
	public AppointmentView createAppointment(CreateAppointmentCommand command) {
		validatePatient(command.patientId());
		requireActiveDoctorAndDepartment(command.branchId(), command.doctorId(), command.departmentId());
		Appointment appointment = new Appointment();
		appointment.setBranchId(command.branchId());
		appointment.setFinancialYearId(command.financialYearId());
		appointment.setAppointmentNo("APT-DRAFT");
		appointment.setPatientId(command.patientId());
		appointment.setPatientCategoryId(command.patientCategoryId());
		appointment.setDepartmentId(command.departmentId());
		appointment.setDoctorId(command.doctorId());
		appointment.setAppointmentDate(command.appointmentDate());
		appointment.setStartTime(command.startTime());
		appointment.setEndTime(command.endTime());
		appointment.setAppointmentType(command.appointmentType());
		appointment.setAppointmentSource(command.appointmentSource());
		appointment.setReason(command.reason());
		appointment.setRemarks(command.remarks());
		appointment.setCreatedBy(command.createdBy());
		appointment = appointmentRepository.save(appointment);
		appointment.setAppointmentNo(generateNumber(command.branchId(), "APPOINTMENT", "APPOINTMENT", "opd.appointment", appointment.getId(), null, command.createdBy()));
		return AppointmentView.from(appointmentRepository.save(appointment));
	}

	@Override
	public OpdVisitView startOpdVisit(StartOpdVisitCommand command) {
		PatientView patient = validatePatient(command.patientId());
		requireActiveDoctorAndDepartment(command.branchId(), command.doctorId(), command.departmentId());
		Long patientCategoryId = command.patientCategoryId() == null ? patient.patientCategoryId() : command.patientCategoryId();
		VisitCategoryView visitCategory = masterPublicApi.findVisitCategory(command.branchId(), command.visitCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Visit category not found"));
		VisitPolicyView visitPolicy = masterPublicApi.resolveVisitPolicy(command.branchId(), command.visitCategoryId(), patientCategoryId)
				.orElseThrow(() -> new IllegalArgumentException("Visit policy not configured"));
		validateVisitPolicy(command, visitCategory, visitPolicy);

		OpdVisit visit = new OpdVisit();
		visit.setBranchId(command.branchId());
		visit.setOpdNo("OPD-DRAFT");
		visit.setPatientId(command.patientId());
		visit.setAppointmentId(command.appointmentId());
		visit.setPatientCategoryId(patientCategoryId);
		visit.setBillingMode(command.billingMode() == null ? defaultBillingMode(patientCategoryId) : command.billingMode());
		visit.setCorporateId(command.corporateId() == null ? patient.corporateId() : command.corporateId());
		visit.setCorporateAgreementId(command.corporateAgreementId());
		visit.setVisitCategoryId(command.visitCategoryId());
		visit.setParentOpdVisitId(command.parentOpdVisitId());
		visit.setDepartmentId(command.departmentId());
		visit.setDoctorId(command.doctorId());
		visit.setReferralSourceId(command.referralSourceId());
		visit.setEmergencyFlag(visitCategory.emergency());
		visit.setMedicoLegalFlag(Boolean.TRUE.equals(command.medicoLegalFlag()));
		visit.setQueuePriority(visitCategory.emergency() ? 1 : visitCategory.queuePriority());
		visit.setCreatedBy(command.createdBy());
		visit = opdVisitRepository.save(visit);
		visit.setOpdNo(generateNumber(command.branchId(), "OPD_VISIT", "OPD", "opd.opd_visit", visit.getId(), command.departmentId(), command.createdBy()));
		visit = opdVisitRepository.save(visit);

		QueueView queue = null;
		if (visitPolicy.autoGenerateToken()) {
			queue = generateToken(visit.getId());
			visit = opdVisitRepository.findByIdAndDeletedFalse(visit.getId()).orElseThrow();
		}
		if (command.complaints() != null && !command.complaints().isEmpty()) {
			saveComplaints(visit.getId(), command.complaints());
		}
		if (command.appointmentId() != null) {
			Long convertedVisitId = visit.getId();
			appointmentRepository.findById(command.appointmentId()).ifPresent(appointment -> appointment.markConverted(convertedVisitId));
		}
		if (visitPolicy.autoCreateBill()) {
			createDraftOpdBill(visit, visitPolicy);
			visit = opdVisitRepository.findByIdAndDeletedFalse(visit.getId()).orElseThrow();
		}
		return OpdVisitView.from(visit, queue);
	}

	@Override
	public QueueView generateToken(Long opdVisitId) {
		OpdVisit visit = findVisitEntity(opdVisitId);
		Optional<OpdQueue> existing = opdQueueRepository.findByOpdVisitIdAndDeletedFalse(opdVisitId);
		if (existing.isPresent()) {
			return QueueView.from(existing.get());
		}
		int nextToken = opdQueueRepository.maxTokenForDoctorDate(visit.getBranchId(), visit.getDoctorId(), visit.getVisitDate()) + 1;
		OpdQueue queue = new OpdQueue();
		queue.setBranchId(visit.getBranchId());
		queue.setOpdVisitId(visit.getId());
		queue.setPatientId(visit.getPatientId());
		queue.setDepartmentId(visit.getDepartmentId());
		queue.setDoctorId(visit.getDoctorId());
		queue.setQueueDate(visit.getVisitDate());
		queue.setTokenNo(nextToken);
		queue.setQueuePriority(visit.getQueuePriority());
		queue.setCreatedBy(null);
		queue = opdQueueRepository.save(queue);
		visit.assignToken(nextToken);
		opdVisitRepository.save(visit);
		return QueueView.from(queue);
	}

	@Override
	public void callPatient(Long queueId) {
		OpdQueue queue = opdQueueRepository.findByIdAndDeletedFalse(queueId)
				.orElseThrow(() -> new IllegalArgumentException("Queue record not found"));
		queue.call(null);
		opdQueueRepository.save(queue);
	}

	@Override
	public void startConsultation(Long opdVisitId) {
		OpdVisit visit = findVisitEntity(opdVisitId);
		visit.markInConsultation();
		opdVisitRepository.save(visit);
		opdQueueRepository.findByOpdVisitIdAndDeletedFalse(opdVisitId).ifPresent(queue -> {
			queue.start(null);
			opdQueueRepository.save(queue);
		});
	}

	@Override
	public void saveComplaints(Long opdVisitId, List<ComplaintCommand> complaints) {
		OpdVisit visit = findVisitEntity(opdVisitId);
		for (ComplaintCommand command : complaints) {
			if (!StringUtils.hasText(command.complaintText())) {
				throw new IllegalArgumentException("Complaint text is required");
			}
			OpdVisitComplaint complaint = new OpdVisitComplaint();
			complaint.setBranchId(visit.getBranchId());
			complaint.setOpdVisitId(visit.getId());
			complaint.setPatientId(visit.getPatientId());
			complaint.setComplaintId(command.complaintId());
			complaint.setComplaintText(command.complaintText());
			complaint.setDurationValue(command.durationValue());
			complaint.setDurationUnit(command.durationUnit());
			complaint.setSeverity(command.severity());
			complaint.setRemarks(command.remarks());
			complaint.setCreatedBy(command.createdBy());
			complaintRepository.save(complaint);
		}
		visit.setChiefComplaintText(complaints.getFirst().complaintText());
		opdVisitRepository.save(visit);
	}

	@Override
	public void saveVitals(SaveVitalCommand command) {
		OpdVisit visit = findVisitEntity(command.opdVisitId());
		Vital vital = new Vital();
		vital.setBranchId(visit.getBranchId());
		vital.setOpdVisitId(visit.getId());
		vital.setPatientId(visit.getPatientId());
		vital.setHeightCm(command.heightCm());
		vital.setWeightKg(command.weightKg());
		vital.setTemperatureC(command.temperatureC());
		vital.setPulsePerMin(command.pulsePerMin());
		vital.setRespiratoryRate(command.respiratoryRate());
		vital.setSystolicBp(command.systolicBp());
		vital.setDiastolicBp(command.diastolicBp());
		vital.setSpo2Percent(command.spo2Percent());
		vital.setBloodSugarRandom(command.bloodSugarRandom());
		vital.setPainScore(command.painScore());
		vital.setRecordedAt(command.recordedAt());
		vital.setRecordedBy(command.recordedBy());
		vitalRepository.save(vital);
	}

	@Override
	public ConsultationNoteView saveConsultationNote(SaveConsultationCommand command) {
		OpdVisit visit = findVisitEntity(command.opdVisitId());
		ConsultationNote note = consultationNoteRepository.findByOpdVisitIdAndDeletedFalse(visit.getId()).orElseGet(ConsultationNote::new);
		note.ensureEditable();
		note.setBranchId(visit.getBranchId());
		note.setOpdVisitId(visit.getId());
		note.setPatientId(visit.getPatientId());
		note.setDoctorId(visit.getDoctorId());
		note.setChiefComplaint(command.chiefComplaint());
		note.setHistoryOfPresentIllness(command.historyOfPresentIllness());
		note.setPastHistory(command.pastHistory());
		note.setFamilyHistory(command.familyHistory());
		note.setPersonalHistory(command.personalHistory());
		note.setExaminationFindings(command.examinationFindings());
		note.setProvisionalDiagnosis(command.provisionalDiagnosis());
		note.setFinalDiagnosis(command.finalDiagnosis());
		note.setTreatmentPlan(command.treatmentPlan());
		note.setDoctorAdvice(command.doctorAdvice());
		note.setFollowUpRequired(Boolean.TRUE.equals(command.followUpRequired()));
		note.setFollowUpAfterDays(command.followUpAfterDays());
		note.setFollowUpDate(command.followUpDate());
		note.setCreatedBy(command.savedBy());
		note.touch(command.savedBy());
		if (Boolean.TRUE.equals(command.sign())) {
			note.sign(command.savedBy());
			visit.markConsultationDone();
			visit.setProvisionalDiagnosis(command.finalDiagnosis() == null ? command.provisionalDiagnosis() : command.finalDiagnosis());
			opdVisitRepository.save(visit);
		}
		ConsultationNote saved = consultationNoteRepository.save(note);
		saveDiagnoses(visit, command.diagnoses());
		return ConsultationNoteView.from(saved);
	}

	@Override
	public PrescriptionView savePrescription(SavePrescriptionCommand command) {
		OpdVisit visit = findVisitEntity(command.opdVisitId());
		Prescription prescription = prescriptionRepository.findFirstByOpdVisitIdAndDeletedFalseOrderByIdDesc(visit.getId()).orElseGet(Prescription::new);
		prescription.ensureEditable();
		prescription.setBranchId(visit.getBranchId());
		prescription.setFinancialYearId(command.financialYearId());
		prescription.setPrescriptionNo(prescription.getPrescriptionNo() == null ? "RX-DRAFT" : prescription.getPrescriptionNo());
		prescription.setOpdVisitId(visit.getId());
		prescription.setPatientId(visit.getPatientId());
		prescription.setDoctorId(visit.getDoctorId());
		prescription.setPrescriptionDate(command.prescriptionDate());
		prescription.setGeneralAdvice(command.generalAdvice());
		prescription.setCreatedBy(command.savedBy());
		prescription.touch(command.savedBy());
		prescription = prescriptionRepository.save(prescription);
		if (prescription.getPrescriptionNo().startsWith("RX-DRAFT")) {
			prescription.setPrescriptionNo(generateNumber(visit.getBranchId(), "PRESCRIPTION", "OPD", "opd.prescription", prescription.getId(), visit.getDepartmentId(), command.savedBy()));
		}
		savePrescriptionLines(prescription.getId(), command.lines());
		if (Boolean.TRUE.equals(command.sign())) {
			prescription.sign(command.savedBy());
		}
		return PrescriptionView.from(prescriptionRepository.save(prescription));
	}

	@Override
	public InvestigationAdviceView createInvestigationAdvice(CreateInvestigationAdviceCommand command) {
		OpdVisit visit = findVisitEntity(command.opdVisitId());
		InvestigationAdvice advice = new InvestigationAdvice();
		advice.setBranchId(visit.getBranchId());
		advice.setFinancialYearId(command.financialYearId());
		advice.setAdviceNo("ADV-DRAFT");
		advice.setOpdVisitId(visit.getId());
		advice.setPatientId(visit.getPatientId());
		advice.setDoctorId(visit.getDoctorId());
		advice.setAdviceDate(command.adviceDate());
		advice.setClinicalNote(command.clinicalNote());
		advice.setCreatedBy(command.createdBy());
		advice = investigationAdviceRepository.save(advice);
		advice.setAdviceNo(generateNumber(visit.getBranchId(), "LAB_ORDER", "OPD", "opd.investigation_advice", advice.getId(), visit.getDepartmentId(), command.createdBy()));
		saveInvestigationLines(advice.getId(), command.lines());
		return InvestigationAdviceView.from(investigationAdviceRepository.save(advice));
	}

	@Override
	public void completeVisit(Long opdVisitId) {
		OpdVisit visit = findVisitEntity(opdVisitId);
		ConsultationNote note = consultationNoteRepository.findByOpdVisitIdAndDeletedFalse(opdVisitId)
				.orElseThrow(() -> new IllegalStateException("Consultation note is required before completion"));
		if (!"SIGNED".equals(note.getNoteStatus())) {
			throw new IllegalStateException("Consultation note must be SIGNED before completion");
		}
		opdQueueRepository.findByOpdVisitIdAndDeletedFalse(opdVisitId).ifPresent(queue -> {
			if (!"DONE".equals(queue.getQueueStatus())) {
				queue.complete(null);
				opdQueueRepository.save(queue);
			}
		});
		boolean unsignedPrescription = prescriptionRepository.findByOpdVisitIdAndDeletedFalse(opdVisitId).stream()
				.anyMatch(prescription -> !"SIGNED".equals(prescription.getPrescriptionStatus()));
		if (unsignedPrescription) {
			throw new IllegalStateException("Prescription must be SIGNED before completion");
		}
		if (visit.getBillId() != null && !List.of("PAID", "CREDIT").contains(visit.getBillingStatus())) {
			throw new IllegalStateException("OPD bill must be PAID or CREDIT before completion");
		}
		visit.complete(null);
		opdVisitRepository.save(visit);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<OpdVisitView> findVisit(Long opdVisitId) {
		return opdVisitRepository.findByIdAndDeletedFalse(opdVisitId)
				.map(visit -> OpdVisitView.from(visit, opdQueueRepository.findByOpdVisitIdAndDeletedFalse(opdVisitId).map(QueueView::from).orElse(null)));
	}

	@Override
	@Transactional(readOnly = true)
	public List<OpdVisitView> findPatientVisitHistory(Long patientId) {
		return opdVisitRepository.findByPatientIdAndDeletedFalseOrderByVisitDateDescVisitTimeDesc(patientId)
				.stream()
				.map(visit -> OpdVisitView.from(visit, opdQueueRepository.findByOpdVisitIdAndDeletedFalse(visit.getId()).map(QueueView::from).orElse(null)))
				.toList();
	}

	void markBillCreated(OpdBillCreatedEvent event) {
		opdVisitRepository.findByIdAndDeletedFalse(event.opdVisitId()).ifPresent(visit -> {
			visit.updateBilling(event.billId(), "DRAFT_BILL");
			opdVisitRepository.save(visit);
		});
	}

	private PatientView validatePatient(Long patientId) {
		PatientView patient = patientPublicApi.findById(patientId)
				.orElseThrow(() -> new IllegalArgumentException("Patient not found"));
		if ("MERGED".equals(patient.patientStatus()) || "BLOCKED".equals(patient.patientStatus())) {
			throw new IllegalStateException("This patient cannot be used for OPD visit");
		}
		return patient;
	}

	private void requireActiveDoctorAndDepartment(Long branchId, Long doctorId, Long departmentId) {
		masterPublicApi.findDoctor(branchId, doctorId).orElseThrow(() -> new IllegalArgumentException("Doctor not found or inactive"));
		masterPublicApi.findDepartment(branchId, departmentId).orElseThrow(() -> new IllegalArgumentException("Department not found or inactive"));
	}

	private void validateVisitPolicy(StartOpdVisitCommand command, VisitCategoryView visitCategory, VisitPolicyView policy) {
		if (visitCategory.requiresOldVisit() && command.parentOpdVisitId() == null) {
			throw new IllegalArgumentException("Parent OPD visit is required for this visit category");
		}
		if (policy.sameDoctorRequired() && command.parentOpdVisitId() != null) {
			OpdVisit parent = findVisitEntity(command.parentOpdVisitId());
			if (!parent.getDoctorId().equals(command.doctorId())) {
				throw new IllegalArgumentException("Same doctor is required by visit policy");
			}
		}
		if (policy.sameDepartmentRequired() && command.parentOpdVisitId() != null) {
			OpdVisit parent = findVisitEntity(command.parentOpdVisitId());
			if (!parent.getDepartmentId().equals(command.departmentId())) {
				throw new IllegalArgumentException("Same department is required by visit policy");
			}
		}
	}

	private String defaultBillingMode(Long patientCategoryId) {
		return patientCategoryId == null ? "CASH" : "CASH";
	}

	private void createDraftOpdBill(OpdVisit visit, VisitPolicyView policy) {
		Optional<TariffPlanView> tariffPlan = masterPublicApi.resolveTariffPlan(visit.getBranchId(), visit.getPatientCategoryId(), visit.getCorporateId(), visit.getVisitDate());
		BillView bill = billingPublicApi.createDraftBill(new CreateBillCommand(
				visit.getBranchId(),
				visit.getFinancialYearId(),
				"OPD",
				"REGULAR",
				visit.getPatientId(),
				visit.getId(),
				null,
				null,
				visit.getPatientCategoryId(),
				visit.getCorporateId(),
				tariffPlan.map(TariffPlanView::id).orElse(null),
				visit.getVisitDate(),
				null));
		visit.attachDraftBill(bill.id());
		opdVisitRepository.save(visit);
		addPolicyServiceLine(bill.id(), visit, tariffPlan, policy.registrationServiceId());
		addPolicyServiceLine(bill.id(), visit, tariffPlan, policy.consultationServiceId());
	}

	private void addPolicyServiceLine(Long billId, OpdVisit visit, Optional<TariffPlanView> tariffPlan, Long serviceId) {
		if (serviceId == null || tariffPlan.isEmpty()) {
			return;
		}
		Optional<ServiceView> service = masterPublicApi.findService(visit.getBranchId(), serviceId);
		Optional<ServiceRateView> rate = masterPublicApi.resolveServiceRate(visit.getBranchId(), tariffPlan.get().id(), serviceId, visit.getVisitDate());
		if (service.isEmpty() || rate.isEmpty()) {
			return;
		}
		billingPublicApi.addBillLine(new AddBillLineCommand(
				billId,
				"OPD",
				"opd.opd_visit",
				visit.getId(),
				serviceId,
				service.get().code(),
				service.get().name(),
				visit.getDoctorId(),
				visit.getDepartmentId(),
				BigDecimal.ONE,
				rate.get().rate(),
				BigDecimal.ZERO,
				service.get().gstRate(),
				null));
	}

	private void saveDiagnoses(OpdVisit visit, List<DiagnosisCommand> commands) {
		if (commands == null) {
			return;
		}
		for (DiagnosisCommand command : commands) {
			if (!StringUtils.hasText(command.diagnosisText())) {
				continue;
			}
			Diagnosis diagnosis = new Diagnosis();
			diagnosis.setBranchId(visit.getBranchId());
			diagnosis.setOpdVisitId(visit.getId());
			diagnosis.setPatientId(visit.getPatientId());
			diagnosis.setDoctorId(visit.getDoctorId());
			diagnosis.setDiagnosisType(command.diagnosisType());
			diagnosis.setDiagnosisText(command.diagnosisText());
			diagnosis.setIcdCode(command.icdCode());
			diagnosis.setPrimaryDiagnosis(Boolean.TRUE.equals(command.primaryDiagnosis()));
			diagnosis.setCreatedBy(command.createdBy());
			diagnosisRepository.save(diagnosis);
		}
	}

	private void savePrescriptionLines(Long prescriptionId, List<PrescriptionLineCommand> lines) {
		if (lines == null) {
			return;
		}
		for (PrescriptionLineCommand command : lines) {
			if (!StringUtils.hasText(command.medicineName())) {
				continue;
			}
			PrescriptionLine line = new PrescriptionLine();
			line.setPrescriptionId(prescriptionId);
			line.setItemId(command.itemId());
			line.setMedicineName(command.medicineName());
			line.setMedicineType(command.medicineType());
			line.setStrength(command.strength());
			line.setDosage(command.dosage());
			line.setFrequency(command.frequency());
			line.setRoute(command.route());
			line.setDurationDays(command.durationDays());
			line.setQuantity(command.quantity());
			line.setBeforeAfterFood(command.beforeAfterFood());
			line.setInstruction(command.instruction());
			line.setSortOrder(command.sortOrder() == null ? 1 : command.sortOrder());
			line.setCreatedBy(command.createdBy());
			prescriptionLineRepository.save(line);
		}
	}

	private void saveInvestigationLines(Long adviceId, List<InvestigationAdviceLineCommand> lines) {
		if (lines == null) {
			return;
		}
		for (InvestigationAdviceLineCommand command : lines) {
			if (!StringUtils.hasText(command.serviceName())) {
				continue;
			}
			InvestigationAdviceLine line = new InvestigationAdviceLine();
			line.setAdviceId(adviceId);
			line.setInvestigationType(command.investigationType());
			line.setServiceId(command.serviceId());
			line.setServiceCode(command.serviceCode());
			line.setServiceName(command.serviceName());
			line.setPriority(command.priority());
			line.setNotes(command.notes());
			line.setCreatedBy(command.createdBy());
			investigationAdviceLineRepository.save(line);
		}
	}

	private OpdVisit findVisitEntity(Long opdVisitId) {
		return opdVisitRepository.findByIdAndDeletedFalse(opdVisitId)
				.orElseThrow(() -> new IllegalArgumentException("OPD visit not found"));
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
