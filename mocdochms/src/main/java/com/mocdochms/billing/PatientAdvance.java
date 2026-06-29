package com.mocdochms.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "patient_advance")
public class PatientAdvance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String advanceNo;
	@Column(nullable = false)
	private Long patientId;
	private Long ipdAdmissionId;
	private Long receiptId;
	@Column(nullable = false)
	private LocalDate advanceDate = LocalDate.now();
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal advanceAmount;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal adjustedAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal refundedAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal balanceAmount = BigDecimal.ZERO;
	@Column(nullable = false, length = 40)
	private String advanceStatus = "ACTIVE";
	private String remarks;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@jakarta.persistence.Version
	private long version;

	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setAdvanceNo(String advanceNo) { this.advanceNo = advanceNo; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setIpdAdmissionId(Long ipdAdmissionId) { this.ipdAdmissionId = ipdAdmissionId; }
	public void setReceiptId(Long receiptId) { this.receiptId = receiptId; }
	public void setAdvanceDate(LocalDate advanceDate) { this.advanceDate = advanceDate; }
	public void setAdvanceAmount(BigDecimal advanceAmount) { this.advanceAmount = advanceAmount; }
	public void setBalanceAmount(BigDecimal balanceAmount) { this.balanceAmount = balanceAmount; }
	public void setRemarks(String remarks) { this.remarks = remarks; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
