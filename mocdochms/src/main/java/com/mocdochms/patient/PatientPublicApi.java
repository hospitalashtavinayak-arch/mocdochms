package com.mocdochms.patient;

import java.util.List;
import java.util.Optional;

public interface PatientPublicApi {

	PatientView registerPatient(RegisterPatientCommand command);

	Optional<PatientView> findByPatientNo(Long branchId, String patientNo);

	Optional<PatientView> findById(Long patientId);

	List<PatientSearchView> searchPatients(PatientSearchCommand command);

	List<DuplicateCandidateView> findDuplicateCandidates(Long patientId);

	Long requestPatientMerge(RequestPatientMergeCommand command);

	void approvePatientMerge(Long mergeRequestId);

	void executePatientMerge(Long mergeRequestId);
}
