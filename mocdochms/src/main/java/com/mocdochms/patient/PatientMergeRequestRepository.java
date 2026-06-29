package com.mocdochms.patient;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientMergeRequestRepository extends JpaRepository<PatientMergeRequest, Long> {
	Optional<PatientMergeRequest> findById(Long id);
}
