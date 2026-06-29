package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DischargeRequestRepository extends JpaRepository<DischargeRequest, Long> {
	Optional<DischargeRequest> findFirstByAdmissionIdOrderByRequestedAtDesc(Long admissionId);
}
