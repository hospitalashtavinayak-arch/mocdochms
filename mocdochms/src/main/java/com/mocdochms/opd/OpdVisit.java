package com.mocdochms.opd;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "opd_visit")
public class OpdVisit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String opdNo;
	private Long patientId;
	private Long appointmentId;
	private Long patientCategoryId;
	private String billingMode = "CASH";
	private Long corporateId;
	private Long corporateAgreementId;
	private Long visitCategoryId;
	private Long parentOpdVisitId;
	private Long departmentId;
	private Long doctorId;
	private Long referralSourceId;
	private LocalDate visitDate = LocalDate.now();
	private LocalTime visitTime = LocalTime.now();
	private String visitStatus = "REGISTERED";
	private String billingStatus = "NOT_BILLED";
	private boolean emergencyFlag;
	private boolean medicoLegalFlag;
	private String chiefComplaintText;
	private String provisionalDiagnosis;
	private Integer tokenNo;
	private int queuePriority = 5;
	private Long billId;
	private Instant completedAt;
	private Long completedBy;
	private Instant cancelledAt;
	private Long cancelledBy;
	private String cancellationReason;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public Long getFinancialYearId() { return financialYearId; }
	public String getOpdNo() { return opdNo; }
	public Long getPatientId() { return patientId; }
	public Long getAppointmentId() { return appointmentId; }
	public Long getPatientCategoryId() { return patientCategoryId; }
	public String getBillingMode() { return billingMode; }
	public Long getCorporateId() { return corporateId; }
	public Long getVisitCategoryId() { return visitCategoryId; }
	public Long getParentOpdVisitId() { return parentOpdVisitId; }
	public Long getDepartmentId() { return departmentId; }
	public Long getDoctorId() { return doctorId; }
	public LocalDate getVisitDate() { return visitDate; }
	public LocalTime getVisitTime() { return visitTime; }
	public String getVisitStatus() { return visitStatus; }
	public String getBillingStatus() { return billingStatus; }
	public boolean isEmergencyFlag() { return emergencyFlag; }
	public Integer getTokenNo() { return tokenNo; }
	public int getQueuePriority() { return queuePriority; }
	public Long getBillId() { return billId; }
	public boolean isDeleted() { return deleted; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setOpdNo(String opdNo) { this.opdNo = opdNo; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
	public void setPatientCategoryId(Long patientCategoryId) { this.patientCategoryId = patientCategoryId; }
	public void setBillingMode(String billingMode) { this.billingMode = billingMode == null ? "CASH" : billingMode; }
	public void setCorporateId(Long corporateId) { this.corporateId = corporateId; }
	public void setCorporateAgreementId(Long corporateAgreementId) { this.corporateAgreementId = corporateAgreementId; }
	public void setVisitCategoryId(Long visitCategoryId) { this.visitCategoryId = visitCategoryId; }
	public void setParentOpdVisitId(Long parentOpdVisitId) { this.parentOpdVisitId = parentOpdVisitId; }
	public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
	public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
	public void setReferralSourceId(Long referralSourceId) { this.referralSourceId = referralSourceId; }
	public void setEmergencyFlag(boolean emergencyFlag) { this.emergencyFlag = emergencyFlag; }
	public void setMedicoLegalFlag(boolean medicoLegalFlag) { this.medicoLegalFlag = medicoLegalFlag; }
	public void setQueuePriority(int queuePriority) { this.queuePriority = Math.max(1, Math.min(10, queuePriority)); }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
	public void setChiefComplaintText(String chiefComplaintText) { this.chiefComplaintText = chiefComplaintText; }
	public void setProvisionalDiagnosis(String provisionalDiagnosis) { this.provisionalDiagnosis = provisionalDiagnosis; }
	public void assignToken(int tokenNo) {
		this.tokenNo = tokenNo;
		this.visitStatus = "WAITING";
		this.updatedAt = Instant.now();
	}
	public void markInConsultation() {
		this.visitStatus = "IN_CONSULTATION";
		this.updatedAt = Instant.now();
	}
	public void markConsultationDone() {
		this.visitStatus = "CONSULTATION_DONE";
		this.updatedAt = Instant.now();
	}
	public void attachDraftBill(Long billId) {
		this.billId = billId;
		this.billingStatus = "DRAFT_BILL";
		this.updatedAt = Instant.now();
	}
	public void updateBilling(Long billId, String billingStatus) {
		this.billId = billId;
		this.billingStatus = billingStatus;
		this.updatedAt = Instant.now();
	}
	public void complete(Long userId) {
		this.visitStatus = "COMPLETED";
		this.completedAt = Instant.now();
		this.completedBy = userId;
		this.updatedAt = Instant.now();
	}
}
