package com.mocdochms.ipd;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DischargeClearanceRepository extends JpaRepository<DischargeClearance, Long> {
	List<DischargeClearance> findByAdmissionId(Long admissionId);
}
