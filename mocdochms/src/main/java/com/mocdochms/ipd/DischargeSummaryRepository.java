package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DischargeSummaryRepository extends JpaRepository<DischargeSummary, Long> {
	Optional<DischargeSummary> findByAdmissionIdAndDeletedFalse(Long admissionId);
}
