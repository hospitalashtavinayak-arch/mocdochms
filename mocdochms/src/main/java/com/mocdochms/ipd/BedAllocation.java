package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ipd_bed_allocation")
public class BedAllocation {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	Long wardId;
	Long roomId;
	Long bedId;
	Instant allocationStartAt = Instant.now();
	Instant allocationEndAt;
	String allocationStatus = "ACTIVE";
	String allocationReason;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;
	boolean deleted;
	@jakarta.persistence.Version
	long version;

	void close(String status, Long userId) {
		allocationStatus = status;
		allocationEndAt = Instant.now();
		updatedAt = Instant.now();
		updatedBy = userId;
	}
}
