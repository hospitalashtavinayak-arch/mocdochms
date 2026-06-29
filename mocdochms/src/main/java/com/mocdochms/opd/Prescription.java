package com.mocdochms.opd;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "prescription")
public class Prescription {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long financialYearId;
	private String prescriptionNo;
	private Long opdVisitId;
	private Long patientId;
	private Long doctorId;
	private LocalDate prescriptionDate = LocalDate.now();
	@Lob
	private String generalAdvice;
	private String prescriptionStatus = "DRAFT";
	private Instant signedAt;
	private Long signedBy;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;
	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public String getPrescriptionNo() { return prescriptionNo; }
	public Long getOpdVisitId() { return opdVisitId; }
	public Long getPatientId() { return patientId; }
	public Long getDoctorId() { return doctorId; }
	public String getPrescriptionStatus() { return prescriptionStatus; }
	public void ensureEditable() { if ("SIGNED".equals(prescriptionStatus)) throw new IllegalStateException("SIGNED prescription is not directly editable"); }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setPrescriptionNo(String prescriptionNo) { this.prescriptionNo = prescriptionNo; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate == null ? LocalDate.now() : prescriptionDate; }
	public void setGeneralAdvice(String generalAdvice) { this.generalAdvice = generalAdvice; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
	public void touch(Long userId) { this.updatedAt = Instant.now(); this.updatedBy = userId; }
	public void sign(Long userId) { this.prescriptionStatus = "SIGNED"; this.signedAt = Instant.now(); this.signedBy = userId; touch(userId); }
}
