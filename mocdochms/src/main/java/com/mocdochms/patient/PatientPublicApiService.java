package com.mocdochms.patient;

import com.mocdochms.numberseries.NumberGenerationRequest;
import com.mocdochms.numberseries.NumberSeriesService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatientPublicApiService implements PatientPublicApi {

	private final PatientRepository patientRepository;
	private final PatientContactRepository contactRepository;
	private final PatientCategoryAssignmentRepository categoryAssignmentRepository;
	private final PatientIdentifierRepository identifierRepository;
	private final EmergencyContactRepository emergencyContactRepository;
	private final PatientDuplicateCandidateRepository duplicateCandidateRepository;
	private final PatientMergeRequestRepository mergeRequestRepository;
	private final PatientMergeAuditRepository mergeAuditRepository;
	private final NumberSeriesService numberSeriesService;
	private final ApplicationEventPublisher eventPublisher;

	public PatientPublicApiService(
			PatientRepository patientRepository,
			PatientContactRepository contactRepository,
			PatientCategoryAssignmentRepository categoryAssignmentRepository,
			PatientIdentifierRepository identifierRepository,
			EmergencyContactRepository emergencyContactRepository,
			PatientDuplicateCandidateRepository duplicateCandidateRepository,
			PatientMergeRequestRepository mergeRequestRepository,
			PatientMergeAuditRepository mergeAuditRepository,
			NumberSeriesService numberSeriesService,
			ApplicationEventPublisher eventPublisher) {
		this.patientRepository = patientRepository;
		this.contactRepository = contactRepository;
		this.categoryAssignmentRepository = categoryAssignmentRepository;
		this.identifierRepository = identifierRepository;
		this.emergencyContactRepository = emergencyContactRepository;
		this.duplicateCandidateRepository = duplicateCandidateRepository;
		this.mergeRequestRepository = mergeRequestRepository;
		this.mergeAuditRepository = mergeAuditRepository;
		this.numberSeriesService = numberSeriesService;
		this.eventPublisher = eventPublisher;
	}

	@Override
	public PatientView registerPatient(RegisterPatientCommand command) {
		Patient patient = new Patient();
		patient.setBranchId(command.branchId());
		patient.setFinancialYearId(command.financialYearId());
		patient.setPatientNo("UHID-DRAFT");
		patient.setTitle(command.title());
		patient.setFirstName(command.firstName());
		patient.setMiddleName(command.middleName());
		patient.setLastName(command.lastName());
		patient.setDisplayName(buildDisplayName(command));
		patient.setGender(command.gender());
		patient.setDateOfBirth(command.dateOfBirth());
		patient.setAgeYears(command.ageYears());
		patient.setAgeMonths(command.ageMonths());
		patient.setAgeDays(command.ageDays());
		patient.setAgeText(buildAgeText(command.ageYears(), command.ageMonths(), command.ageDays()));
		patient.setCurrentPatientCategoryId(command.patientCategoryId());
		patient.setCurrentCorporateId(command.corporateId());
		patient.setCreatedBy(command.createdBy());
		Patient saved = patientRepository.save(patient);
		saved.setPatientNo(numberSeriesService.assignFinalNumber(new NumberGenerationRequest(
				command.branchId(), "PATIENT_UHID", "PATIENT", "patient.patient", saved.getId(),
				null, null, null, null, null, command.createdBy(), null, null)).generatedNumber());
		saved = patientRepository.save(saved);

		PatientContact contact = saveContact(command, saved.getId());
		saveCategoryAssignment(command, saved.getId());
		saveIdentifiers(command, saved.getId());
		saveEmergencyContact(command, saved.getId());
		createDuplicateCandidates(command, saved);

		eventPublisher.publishEvent(new PatientRegisteredEvent(
				saved.getBranchId(), saved.getId(), saved.getPatientNo(), saved.getDisplayName()));
		return PatientView.from(saved, contact);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<PatientView> findByPatientNo(Long branchId, String patientNo) {
		return patientRepository.findByBranchIdAndPatientNoAndDeletedFalse(branchId, patientNo)
				.map(patient -> PatientView.from(patient, contactRepository.findByPatientIdAndDeletedFalse(patient.getId()).orElse(null)));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<PatientView> findById(Long patientId) {
		return patientRepository.findByIdAndDeletedFalse(patientId)
				.map(patient -> PatientView.from(patient, contactRepository.findByPatientIdAndDeletedFalse(patient.getId()).orElse(null)));
	}

	@Override
	@Transactional(readOnly = true)
	public List<PatientSearchView> searchPatients(PatientSearchCommand command) {
		if (command.name() == null || command.name().isBlank()) {
			return List.of();
		}
		return patientRepository
				.findTop25ByBranchIdAndDisplayNameContainingIgnoreCaseAndDeletedFalseOrderByDisplayNameAsc(command.branchId(), command.name())
				.stream()
				.map(patient -> {
					PatientContact contact = contactRepository.findByPatientIdAndDeletedFalse(patient.getId()).orElse(null);
					return new PatientSearchView(patient.getId(), patient.getPatientNo(), patient.getDisplayName(),
							patient.getGender(), patient.getAgeYears(), contact == null ? null : contact.getMobile(), patient.getPatientStatus());
				})
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<DuplicateCandidateView> findDuplicateCandidates(Long patientId) {
		return duplicateCandidateRepository.findByPrimaryPatientIdOrDuplicatePatientIdOrderByIdDesc(patientId, patientId)
				.stream().map(DuplicateCandidateView::from).toList();
	}

	@Override
	public Long requestPatientMerge(RequestPatientMergeCommand command) {
		if (command.survivorPatientId().equals(command.duplicatePatientId())) {
			throw new IllegalArgumentException("Survivor and duplicate patient cannot be same");
		}
		PatientMergeRequest request = new PatientMergeRequest();
		request.setBranchId(command.branchId());
		request.setSurvivorPatientId(command.survivorPatientId());
		request.setDuplicatePatientId(command.duplicatePatientId());
		request.setDuplicateCandidateId(command.duplicateCandidateId());
		request.setMergeReason(command.mergeReason());
		request.setWorkflowInstanceId(command.workflowInstanceId());
		request.setRequestedBy(command.requestedBy());
		return mergeRequestRepository.save(request).getId();
	}

	@Override
	public void approvePatientMerge(Long mergeRequestId) {
		PatientMergeRequest request = mergeRequestRepository.findById(mergeRequestId)
				.orElseThrow(() -> new IllegalArgumentException("Merge request not found: " + mergeRequestId));
		request.approve(null);
		mergeRequestRepository.save(request);
	}

	@Override
	public void executePatientMerge(Long mergeRequestId) {
		PatientMergeRequest request = mergeRequestRepository.findById(mergeRequestId)
				.orElseThrow(() -> new IllegalArgumentException("Merge request not found: " + mergeRequestId));
		if (!"APPROVED".equals(request.getMergeStatus())) {
			throw new IllegalStateException("Only APPROVED merge request can be executed");
		}
		Patient duplicate = patientRepository.findByIdAndDeletedFalse(request.getDuplicatePatientId())
				.orElseThrow(() -> new IllegalArgumentException("Duplicate patient not found"));
		duplicate.markMerged(request.getSurvivorPatientId(), request.getMergedBy());
		patientRepository.save(duplicate);
		request.markMerged(request.getMergedBy());
		mergeRequestRepository.save(request);
		PatientMergeAudit audit = new PatientMergeAudit();
		audit.setMergeRequestId(request.getId());
		audit.setSourcePatientId(request.getDuplicatePatientId());
		audit.setTargetPatientId(request.getSurvivorPatientId());
		audit.setEntityName("patient.patient");
		audit.setEntityId(request.getDuplicatePatientId());
		audit.setActionTaken("UPDATED_REFERENCE");
		mergeAuditRepository.save(audit);
		eventPublisher.publishEvent(new PatientMergeCompletedEvent(
				request.getBranchId(), request.getSurvivorPatientId(), request.getDuplicatePatientId(), request.getId()));
	}

	private PatientContact saveContact(RegisterPatientCommand command, Long patientId) {
		PatientContact contact = new PatientContact();
		contact.setPatientId(patientId);
		contact.setMobile(command.mobile());
		contact.setAlternateMobile(command.alternateMobile());
		contact.setEmail(command.email());
		contact.setAddressLine1(command.addressLine1());
		contact.setAddressLine2(command.addressLine2());
		contact.setCity(command.city());
		contact.setDistrict(command.district());
		contact.setState(command.state());
		contact.setPincode(command.pincode());
		contact.setCreatedBy(command.createdBy());
		return contactRepository.save(contact);
	}

	private void saveCategoryAssignment(RegisterPatientCommand command, Long patientId) {
		if (command.patientCategoryId() == null) return;
		PatientCategoryAssignment assignment = new PatientCategoryAssignment();
		assignment.setBranchId(command.branchId());
		assignment.setPatientId(patientId);
		assignment.setPatientCategoryId(command.patientCategoryId());
		assignment.setCorporateId(command.corporateId());
		assignment.setCreatedBy(command.createdBy());
		categoryAssignmentRepository.save(assignment);
	}

	private void saveIdentifiers(RegisterPatientCommand command, Long patientId) {
		for (PatientIdentifierCommand item : command.identifiers() == null ? List.<PatientIdentifierCommand>of() : command.identifiers()) {
			PatientIdentifier identifier = new PatientIdentifier();
			identifier.setBranchId(command.branchId());
			identifier.setPatientId(patientId);
			identifier.setIdentifierType(item.identifierType());
			identifier.setIdentifierValue(item.identifierValue());
			identifier.setMaskedValue(item.maskedValue());
			identifier.setVerified(item.verified());
			identifier.setPrimaryIdentifier(item.primaryIdentifier());
			identifier.setCreatedBy(command.createdBy());
			identifierRepository.save(identifier);
		}
	}

	private void saveEmergencyContact(RegisterPatientCommand command, Long patientId) {
		if (command.emergencyContact() == null) return;
		EmergencyContactCommand item = command.emergencyContact();
		EmergencyContact contact = new EmergencyContact();
		contact.setPatientId(patientId);
		contact.setContactName(item.contactName());
		contact.setRelation(item.relation());
		contact.setMobile(item.mobile());
		contact.setAlternateMobile(item.alternateMobile());
		contact.setAddress(item.address());
		contact.setCreatedBy(command.createdBy());
		emergencyContactRepository.save(contact);
	}

	private void createDuplicateCandidates(RegisterPatientCommand command, Patient saved) {
		List<Patient> matches = new ArrayList<>(patientRepository.findLikelyDuplicates(
				command.branchId(), saved.getDisplayName(), saved.getGender(), saved.getAgeYears()));
		matches.removeIf(patient -> patient.getId().equals(saved.getId()));
		for (Patient match : matches) {
			PatientDuplicateCandidate candidate = new PatientDuplicateCandidate();
			candidate.setBranchId(command.branchId());
			candidate.setPrimaryPatientId(match.getId());
			candidate.setDuplicatePatientId(saved.getId());
			candidate.setMatchScore(BigDecimal.valueOf(75));
			candidate.setMatchReason("Name, gender and age matched");
			candidate.setNameMatch(true);
			candidate.setGenderMatch(true);
			duplicateCandidateRepository.save(candidate);
		}
	}

	private String buildDisplayName(RegisterPatientCommand command) {
		return String.join(" ", List.of(command.firstName(), command.middleName() == null ? "" : command.middleName(), command.lastName() == null ? "" : command.lastName()))
				.replaceAll("\\s+", " ").trim();
	}

	private String buildAgeText(Integer years, Integer months, Integer days) {
		if (years == null && months == null && days == null) return null;
		return (years == null ? 0 : years) + "Y " + (months == null ? 0 : months) + "M " + (days == null ? 0 : days) + "D";
	}
}
