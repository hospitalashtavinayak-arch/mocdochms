package com.mocdochms.patient;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientDuplicateCandidateRepository extends JpaRepository<PatientDuplicateCandidate, Long> {
	List<PatientDuplicateCandidate> findByPrimaryPatientIdOrDuplicatePatientIdOrderByIdDesc(Long primaryPatientId, Long duplicatePatientId);
}
