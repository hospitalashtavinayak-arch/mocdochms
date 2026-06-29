package com.mocdochms.patient;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientContactRepository extends JpaRepository<PatientContact, Long> {
	Optional<PatientContact> findByPatientIdAndDeletedFalse(Long patientId);
	List<PatientContact> findByMobileAndDeletedFalse(String mobile);
}
