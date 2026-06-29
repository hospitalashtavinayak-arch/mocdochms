package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patient_merge_request")
public class PatientMergeRequest {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long survivorPatientId;
	@Column(nullable = false)
	private Long duplicatePatientId;
	private Long duplicateCandidateId;
	@Column(nullable = false, length = 500)
	private String mergeReason;
	@Column(nullable = false, length = 40)
	private String mergeStatus = "REQUESTED";
	private Long workflowInstanceId;
	@Column(nullable = false)
	private Long requestedBy;
	private Instant requestedAt = Instant.now();
	private Long approvedBy;
	private Instant approvedAt;
	private Long mergedBy;
	private Instant mergedAt;
	private Instant createdAt = Instant.now();
	private Instant updatedAt;
	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public Long getSurvivorPatientId() { return survivorPatientId; }
	public Long getDuplicatePatientId() { return duplicatePatientId; }
	public String getMergeStatus() { return mergeStatus; }
	public Long getMergedBy() { return mergedBy; }
	public void approve(Long userId) { this.mergeStatus = "APPROVED"; this.approvedBy = userId; this.approvedAt = Instant.now(); }
	public void markMerged(Long userId) { this.mergeStatus = "MERGED"; this.mergedBy = userId; this.mergedAt = Instant.now(); }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setSurvivorPatientId(Long survivorPatientId) { this.survivorPatientId = survivorPatientId; }
	public void setDuplicatePatientId(Long duplicatePatientId) { this.duplicatePatientId = duplicatePatientId; }
	public void setDuplicateCandidateId(Long duplicateCandidateId) { this.duplicateCandidateId = duplicateCandidateId; }
	public void setMergeReason(String mergeReason) { this.mergeReason = mergeReason; }
	public void setWorkflowInstanceId(Long workflowInstanceId) { this.workflowInstanceId = workflowInstanceId; }
	public void setRequestedBy(Long requestedBy) { this.requestedBy = requestedBy; }
}
