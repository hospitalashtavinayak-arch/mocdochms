package com.mocdochms.opd;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpdVisitRepository extends JpaRepository<OpdVisit, Long> {

	Optional<OpdVisit> findByIdAndDeletedFalse(Long id);

	List<OpdVisit> findByPatientIdAndDeletedFalseOrderByVisitDateDescVisitTimeDesc(Long patientId);
}
