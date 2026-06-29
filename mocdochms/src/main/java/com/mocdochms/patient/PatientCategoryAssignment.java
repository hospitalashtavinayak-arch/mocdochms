package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "patient_category_assignment")
public class PatientCategoryAssignment {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long patientId;
	@Column(nullable = false)
	private Long patientCategoryId;
	private Long corporateId;
	private String policyNo;
	private String memberId;
	@Column(nullable = false)
	private LocalDate validFrom = LocalDate.now();
	private LocalDate validTo;
	@Column(nullable = false)
	private boolean primaryCategory = true;
	@Column(nullable = false, length = 40)
	private String approvalStatus = "APPROVED";
	private Long workflowInstanceId;
	private String remarks;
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
	public void setPatientCategoryId(Long patientCategoryId) { this.patientCategoryId = patientCategoryId; }
	public void setCorporateId(Long corporateId) { this.corporateId = corporateId; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
