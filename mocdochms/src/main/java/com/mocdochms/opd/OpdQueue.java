package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "opd_queue")
public class OpdQueue {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long opdVisitId;
	private Long patientId;
	private Long departmentId;
	private Long doctorId;
	private LocalDate queueDate = LocalDate.now();
	private Integer tokenNo;
	private Integer queuePriority = 5;
	private String queueStatus = "WAITING";
	private Instant calledAt;
	private Long calledBy;
	private Instant consultationStartedAt;
	private Long consultationStartedBy;
	private Instant completedAt;
	private Long completedBy;
	private Instant skippedAt;
	private Long skippedBy;
	private String skipReason;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public Long getOpdVisitId() { return opdVisitId; }
	public Long getPatientId() { return patientId; }
	public Long getDoctorId() { return doctorId; }
	public LocalDate getQueueDate() { return queueDate; }
	public Integer getTokenNo() { return tokenNo; }
	public Integer getQueuePriority() { return queuePriority; }
	public String getQueueStatus() { return queueStatus; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }
	public void setTokenNo(Integer tokenNo) { this.tokenNo = tokenNo; }
	public void setQueuePriority(Integer queuePriority) { this.queuePriority = queuePriority; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
	public void call(Long userId) { this.queueStatus = "CALLED"; this.calledAt = Instant.now(); this.calledBy = userId; }
	public void start(Long userId) { this.queueStatus = "IN_CONSULTATION"; this.consultationStartedAt = Instant.now(); this.consultationStartedBy = userId; }
	public void complete(Long userId) { this.queueStatus = "DONE"; this.completedAt = Instant.now(); this.completedBy = userId; }
}
