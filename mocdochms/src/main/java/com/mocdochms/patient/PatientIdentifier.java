package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patient_identifier")
public class PatientIdentifier {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long patientId;
	@Column(nullable = false, length = 50)
	private String identifierType;
	@Column(nullable = false, length = 120)
	private String identifierValue;
	private String maskedValue;
	@Column(nullable = false)
	private boolean verified;
	private Instant verifiedAt;
	private Long verifiedBy;
	@Column(nullable = false)
	private boolean primaryIdentifier;
	@Column(nullable = false)
	private boolean active = true;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@Version
	private long version;
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setIdentifierType(String identifierType) { this.identifierType = identifierType; }
	public void setIdentifierValue(String identifierValue) { this.identifierValue = identifierValue; }
	public void setMaskedValue(String maskedValue) { this.maskedValue = maskedValue; }
	public void setVerified(boolean verified) { this.verified = verified; }
	public void setPrimaryIdentifier(boolean primaryIdentifier) { this.primaryIdentifier = primaryIdentifier; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
