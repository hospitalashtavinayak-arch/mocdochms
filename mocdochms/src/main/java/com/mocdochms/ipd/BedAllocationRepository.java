package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BedAllocationRepository extends JpaRepository<BedAllocation, Long> {
	Optional<BedAllocation> findByAdmissionIdAndAllocationStatusAndDeletedFalse(Long admissionId, String allocationStatus);
	boolean existsByBedIdAndAllocationStatusAndDeletedFalse(Long bedId, String allocationStatus);
}
