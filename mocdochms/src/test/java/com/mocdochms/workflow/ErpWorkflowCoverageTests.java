package com.mocdochms.workflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mocdochms.billing.BillView;
import com.mocdochms.billing.BillingPublicApi;
import com.mocdochms.master.DepartmentView;
import com.mocdochms.master.DoctorView;
import com.mocdochms.master.MasterPublicApi;
import com.mocdochms.master.VisitCategoryView;
import com.mocdochms.master.VisitPolicyView;
import com.mocdochms.numberseries.NumberGenerationResponse;
import com.mocdochms.numberseries.NumberSeriesService;
import com.mocdochms.opd.AppointmentRepository;
import com.mocdochms.opd.ConsultationNote;
import com.mocdochms.opd.ConsultationNoteRepository;
import com.mocdochms.opd.DiagnosisRepository;
import com.mocdochms.opd.InvestigationAdviceLineRepository;
import com.mocdochms.opd.InvestigationAdviceRepository;
import com.mocdochms.opd.OpdPublicApiService;
import com.mocdochms.opd.OpdQueue;
import com.mocdochms.opd.OpdQueueRepository;
import com.mocdochms.opd.OpdVisit;
import com.mocdochms.opd.OpdVisitComplaintRepository;
import com.mocdochms.opd.OpdVisitRepository;
import com.mocdochms.opd.PrescriptionLineRepository;
import com.mocdochms.opd.PrescriptionRepository;
import com.mocdochms.opd.SaveConsultationCommand;
import com.mocdochms.opd.StartOpdVisitCommand;
import com.mocdochms.opd.VitalRepository;
import com.mocdochms.patient.EmergencyContactRepository;
import com.mocdochms.patient.Patient;
import com.mocdochms.patient.PatientCategoryAssignmentRepository;
import com.mocdochms.patient.PatientContact;
import com.mocdochms.patient.PatientContactRepository;
import com.mocdochms.patient.PatientDuplicateCandidateRepository;
import com.mocdochms.patient.PatientIdentifierRepository;
import com.mocdochms.patient.PatientMergeAuditRepository;
import com.mocdochms.patient.PatientMergeRequestRepository;
import com.mocdochms.patient.PatientPublicApi;
import com.mocdochms.patient.PatientPublicApiService;
import com.mocdochms.patient.PatientRepository;
import com.mocdochms.patient.PatientView;
import com.mocdochms.patient.RegisterPatientCommand;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class ErpWorkflowCoverageTests {

	@Test
	void moduleInternalWorkflowRegistersPatientChecksDuplicatesAndGeneratesUhid() {
		PatientRepository patientRepository = mock(PatientRepository.class);
		PatientContactRepository contactRepository = mock(PatientContactRepository.class);
		PatientDuplicateCandidateRepository duplicateRepository = mock(PatientDuplicateCandidateRepository.class);
		NumberSeriesService numberSeriesService = mock(NumberSeriesService.class);

		Patient existing = patient(10L, "UHID-2627/10", "Riya Sharma");
		when(patientRepository.findLikelyDuplicates(1L, "Riya Sharma", "FEMALE", 31)).thenReturn(List.of(existing));
		when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> assignId(invocation.getArgument(0), 11L));
		when(contactRepository.save(any(PatientContact.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(duplicateRepository.findByPrimaryPatientIdOrDuplicatePatientIdOrderByIdDesc(11L, 11L)).thenReturn(List.of());
		when(numberSeriesService.assignFinalNumber(any())).thenReturn(new NumberGenerationResponse("UHID-2627/11", 11, "UHID", "2627", "PATIENT_UHID"));

		PatientPublicApiService service = new PatientPublicApiService(
				patientRepository,
				contactRepository,
				mock(PatientCategoryAssignmentRepository.class),
				mock(PatientIdentifierRepository.class),
				mock(EmergencyContactRepository.class),
				duplicateRepository,
				mock(PatientMergeRequestRepository.class),
				mock(PatientMergeAuditRepository.class),
				numberSeriesService,
				mock(ApplicationEventPublisher.class));

		PatientView registered = service.registerPatient(new RegisterPatientCommand(
				1L, 1L, "Ms", "Riya", null, "Sharma", "FEMALE", null, 31, null, null,
				"9999999999", null, null, null, null, null, null, null, null, null,
				null, List.of(), null, 7L));

		assertThat(registered.patientNo()).isEqualTo("UHID-2627/11");
		assertThat(registered.displayName()).isEqualTo("Riya Sharma");
		assertThat(service.findDuplicateCandidates(11L)).isEmpty();
		verify(duplicateRepository).save(any());
		verify(numberSeriesService).assignFinalNumber(any());
	}

	@Test
	void crossModuleWorkflowCreatesOpdVisitQueueDraftBillAndSignedConsultation() {
		OpdFixture fixture = new OpdFixture();
		OpdPublicApiService service = fixture.service();

		var visit = service.startOpdVisit(new StartOpdVisitCommand(
				1L, 100L, null, 30L, null, 20L, 40L, null, 50L, "CASH",
				null, null, false, List.of(), 7L));

		assertThat(visit.visitStatus()).isEqualTo("WAITING");
		assertThat(visit.billingStatus()).isEqualTo("DRAFT_BILL");
		assertThat(visit.queue().tokenNo()).isEqualTo(1);
		verify(fixture.billingPublicApi).createDraftBill(any());

		service.startConsultation(visit.id());
		assertThat(fixture.visit.getVisitStatus()).isEqualTo("IN_CONSULTATION");

		var note = service.saveConsultationNote(new SaveConsultationCommand(
				visit.id(), "Fever", "2 days", null, null, null, "Normal exam",
				"Viral fever", "Viral fever", "Medication", "Hydration", false,
				null, null, true, List.of(), 7L));

		assertThat(note.noteStatus()).isEqualTo("SIGNED");
		assertThat(fixture.visit.getVisitStatus()).isEqualTo("CONSULTATION_DONE");
	}

	@Test
	void statusLifecycleMovesOpdVisitFromRegisteredToWaitingToConsultationToCompleted() {
		OpdFixture fixture = new OpdFixture();
		OpdPublicApiService service = fixture.service();

		var visit = service.startOpdVisit(new StartOpdVisitCommand(
				1L, 100L, null, 30L, null, 20L, 40L, null, 50L, "CASH",
				null, null, false, List.of(), 7L));
		assertThat(visit.visitStatus()).isEqualTo("WAITING");

		service.startConsultation(visit.id());
		assertThat(fixture.visit.getVisitStatus()).isEqualTo("IN_CONSULTATION");

		service.saveConsultationNote(new SaveConsultationCommand(
				visit.id(), "Fever", null, null, null, null, null, null,
				"Viral fever", null, null, false, null, null, true, List.of(), 7L));
		assertThat(fixture.visit.getVisitStatus()).isEqualTo("CONSULTATION_DONE");

		fixture.visit.updateBilling(900L, "PAID");
		service.completeVisit(visit.id());
		assertThat(fixture.visit.getVisitStatus()).isEqualTo("COMPLETED");
	}

	@Test
	void negativeValidationBlocksDirectEditOfSignedConsultationNote() {
		ConsultationNote note = new ConsultationNote();
		note.sign(7L);

		assertThatThrownBy(note::ensureEditable)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("SIGNED consultation note");
	}

	@Test
	@Disabled("Core workflow/audit API is not present yet; enable when refund approval is routed through Core workflow.")
	void auditWorkflowRefundApprovalMustUseCoreWorkflow() {
	}

	@Test
	@Disabled("Report/MIS service is not present yet; enable when daily collection report exists.")
	void reportMisDailyCollectionMustMatchReceipts() {
	}

	private static Patient patient(Long id, String patientNo, String name) {
		Patient patient = new Patient();
		assignId(patient, id);
		patient.setBranchId(1L);
		patient.setPatientNo(patientNo);
		patient.setFirstName(name.split(" ")[0]);
		patient.setLastName(name.split(" ").length > 1 ? name.split(" ")[1] : null);
		patient.setDisplayName(name);
		patient.setGender("FEMALE");
		patient.setAgeYears(31);
		return patient;
	}

	private static <T> T assignId(T target, Long id) {
		try {
			Field field = target.getClass().getDeclaredField("id");
			field.setAccessible(true);
			if (field.get(target) == null) {
				field.set(target, id);
			}
			return target;
		}
		catch (ReflectiveOperationException ex) {
			throw new IllegalStateException(ex);
		}
	}

	private static final class OpdFixture {
		private final OpdVisitRepository visitRepository = mock(OpdVisitRepository.class);
		private final OpdQueueRepository queueRepository = mock(OpdQueueRepository.class);
		private final ConsultationNoteRepository consultationRepository = mock(ConsultationNoteRepository.class);
		private final PrescriptionRepository prescriptionRepository = mock(PrescriptionRepository.class);
		private final PatientPublicApi patientPublicApi = mock(PatientPublicApi.class);
		private final MasterPublicApi masterPublicApi = mock(MasterPublicApi.class);
		private final BillingPublicApi billingPublicApi = mock(BillingPublicApi.class);
		private final NumberSeriesService numberSeriesService = mock(NumberSeriesService.class);
		private OpdVisit visit;
		private OpdQueue queue;
		private ConsultationNote note;

		private OpdFixture() {
			when(patientPublicApi.findById(100L)).thenReturn(Optional.of(new PatientView(
					100L, 1L, "UHID-2627/100", "Riya Sharma", "FEMALE", null, 31,
					"9999999999", 50L, null, "ACTIVE")));
			when(masterPublicApi.findDoctor(1L, 40L)).thenReturn(Optional.of(new DoctorView(
					40L, 1L, "DOC-40", "Dr Rao", 20L, "MBBS", "Medicine", "9000000000", true, true, true)));
			when(masterPublicApi.findDepartment(1L, 20L)).thenReturn(Optional.of(new DepartmentView(
					20L, 1L, "MED", "Medicine", "CLINICAL", true, true, true)));
			when(masterPublicApi.findVisitCategory(1L, 30L)).thenReturn(Optional.of(new VisitCategoryView(
					30L, 1L, "NEW", "New Visit", 0, true, true, true, false, true, false, 5, true)));
			when(masterPublicApi.resolveVisitPolicy(1L, 30L, 50L)).thenReturn(Optional.of(new VisitPolicyView(
					60L, 1L, 30L, 50L, false, false, false, true, true, null, null, true)));
			when(numberSeriesService.assignFinalNumber(any())).thenReturn(
					new NumberGenerationResponse("OPD-2627/1", 1, "OPD", "2627", "OPD_VISIT"));
			when(billingPublicApi.createDraftBill(any())).thenReturn(new BillView(
					900L, 1L, "BILL-DRAFT-1", "OPD", "REGULAR", 100L, LocalDate.now(),
					BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
					BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, "DRAFT", "UNPAID"));
			when(visitRepository.save(any(OpdVisit.class))).thenAnswer(invocation -> {
				visit = assignId(invocation.getArgument(0), 501L);
				return visit;
			});
			when(visitRepository.findByIdAndDeletedFalse(501L)).thenAnswer(invocation -> Optional.ofNullable(visit));
			when(queueRepository.maxTokenForDoctorDate(any(), any(), any())).thenReturn(0);
			when(queueRepository.save(any(OpdQueue.class))).thenAnswer(invocation -> {
				queue = assignId(invocation.getArgument(0), 701L);
				return queue;
			});
			when(queueRepository.findByOpdVisitIdAndDeletedFalse(501L)).thenAnswer(invocation -> Optional.ofNullable(queue));
			when(consultationRepository.save(any(ConsultationNote.class))).thenAnswer(invocation -> {
				note = assignId(invocation.getArgument(0), 801L);
				return note;
			});
			when(consultationRepository.findByOpdVisitIdAndDeletedFalse(501L)).thenAnswer(invocation -> Optional.ofNullable(note));
			when(prescriptionRepository.findByOpdVisitIdAndDeletedFalse(501L)).thenReturn(new ArrayList<>());
		}

		private OpdPublicApiService service() {
			return new OpdPublicApiService(
					mock(AppointmentRepository.class),
					visitRepository,
					queueRepository,
					mock(OpdVisitComplaintRepository.class),
					mock(VitalRepository.class),
					consultationRepository,
					mock(DiagnosisRepository.class),
					prescriptionRepository,
					mock(PrescriptionLineRepository.class),
					mock(InvestigationAdviceRepository.class),
					mock(InvestigationAdviceLineRepository.class),
					patientPublicApi,
					masterPublicApi,
					billingPublicApi,
					numberSeriesService);
		}
	}
}
