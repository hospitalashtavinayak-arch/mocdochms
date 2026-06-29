package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ipd_discharge_clearance")
public class DischargeClearance {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	String clearanceType;
	String clearanceStatus = "PENDING";
	String remarks;
	Long clearedBy;
	Instant clearedAt;
	Instant createdAt = Instant.now();
	Long createdBy;
	Instant updatedAt;
	Long updatedBy;

	void clear(Long userId) {
		clearanceStatus = "CLEARED";
		clearedBy = userId;
		clearedAt = Instant.now();
		updatedAt = clearedAt;
		updatedBy = userId;
	}
}
