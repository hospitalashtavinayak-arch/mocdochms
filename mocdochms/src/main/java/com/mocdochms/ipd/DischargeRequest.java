package com.mocdochms.ipd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ipd_discharge_request")
public class DischargeRequest {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	Long branchId;
	Long admissionId;
	Long patientId;
	String dischargeType;
	Instant requestedAt = Instant.now();
	Long requestedBy;
	String requestStatus = "REQUESTED";
	Long workflowInstanceId;
	String reason;
	Instant createdAt = Instant.now();
	Instant updatedAt;
}
