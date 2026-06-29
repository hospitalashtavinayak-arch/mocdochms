package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "investigation_advice")
public class InvestigationAdvice {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long financialYearId;
	private String adviceNo;
	private Long opdVisitId;
	private Long patientId;
	private Long doctorId;
	private LocalDate adviceDate = LocalDate.now();
	private String clinicalNote;
	private String adviceStatus = "ADVISED";
	private Long createdLabOrderId;
	private Long createdRadiologyOrderId;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public Long getId() { return id; }
	public String getAdviceNo() { return adviceNo; }
	public Long getOpdVisitId() { return opdVisitId; }
	public Long getPatientId() { return patientId; }
	public Long getDoctorId() { return doctorId; }
	public String getAdviceStatus() { return adviceStatus; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setAdviceNo(String adviceNo) { this.adviceNo = adviceNo; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setAdviceDate(LocalDate adviceDate) { this.adviceDate = adviceDate == null ? LocalDate.now() : adviceDate; }
	public void setClinicalNote(String clinicalNote) { this.clinicalNote = clinicalNote; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
