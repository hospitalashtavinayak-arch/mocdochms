package com.mocdochms.opd;

import java.util.List;
import java.util.Optional;

public interface OpdPublicApi {

	AppointmentView createAppointment(CreateAppointmentCommand command);

	OpdVisitView startOpdVisit(StartOpdVisitCommand command);

	QueueView generateToken(Long opdVisitId);

	void callPatient(Long queueId);

	void startConsultation(Long opdVisitId);

	void saveComplaints(Long opdVisitId, List<ComplaintCommand> complaints);

	void saveVitals(SaveVitalCommand command);

	ConsultationNoteView saveConsultationNote(SaveConsultationCommand command);

	PrescriptionView savePrescription(SavePrescriptionCommand command);

	InvestigationAdviceView createInvestigationAdvice(CreateInvestigationAdviceCommand command);

	void completeVisit(Long opdVisitId);

	Optional<OpdVisitView> findVisit(Long opdVisitId);

	List<OpdVisitView> findPatientVisitHistory(Long patientId);
}
