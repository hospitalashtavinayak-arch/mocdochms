package com.mocdochms.patient;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "patient_duplicate_candidate")
public class PatientDuplicateCandidate {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long primaryPatientId;
	@Column(nullable = false)
	private Long duplicatePatientId;
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal matchScore;
	private String matchReason;
	@Column(nullable = false)
	private boolean mobileMatch;
	@Column(nullable = false)
	private boolean nameMatch;
	@Column(nullable = false)
	private boolean dobMatch;
	@Column(nullable = false)
	private boolean genderMatch;
	@Column(nullable = false)
	private boolean identifierMatch;
	@Column(nullable = false, length = 40)
	private String reviewStatus = "PENDING";
	private Long reviewedBy;
	private Instant reviewedAt;
	private String reviewRemarks;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	public Long getId() { return id; }
	public Long getPrimaryPatientId() { return primaryPatientId; }
	public Long getDuplicatePatientId() { return duplicatePatientId; }
	public BigDecimal getMatchScore() { return matchScore; }
	public String getMatchReason() { return matchReason; }
	public String getReviewStatus() { return reviewStatus; }
	public void markMergeRequested() { this.reviewStatus = "MERGE_REQUESTED"; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setPrimaryPatientId(Long primaryPatientId) { this.primaryPatientId = primaryPatientId; }
	public void setDuplicatePatientId(Long duplicatePatientId) { this.duplicatePatientId = duplicatePatientId; }
	public void setMatchScore(BigDecimal matchScore) { this.matchScore = matchScore; }
	public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
	public void setMobileMatch(boolean mobileMatch) { this.mobileMatch = mobileMatch; }
	public void setNameMatch(boolean nameMatch) { this.nameMatch = nameMatch; }
	public void setGenderMatch(boolean genderMatch) { this.genderMatch = genderMatch; }
}
