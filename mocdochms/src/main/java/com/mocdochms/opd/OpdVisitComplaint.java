package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity(name = "OpdVisitComplaintTransaction")
@Table(name = "opd_visit_complaint")
public class OpdVisitComplaint {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long opdVisitId;
	private Long patientId;
	private Long complaintId;
	private String complaintText;
	private Integer durationValue;
	private String durationUnit;
	private String severity;
	private String remarks;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setComplaintId(Long complaintId) { this.complaintId = complaintId; }
	public void setComplaintText(String complaintText) { this.complaintText = complaintText; }
	public void setDurationValue(Integer durationValue) { this.durationValue = durationValue; }
	public void setDurationUnit(String durationUnit) { this.durationUnit = durationUnit; }
	public void setSeverity(String severity) { this.severity = severity; }
	public void setRemarks(String remarks) { this.remarks = remarks; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
