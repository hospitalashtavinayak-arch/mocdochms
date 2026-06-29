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
import java.time.LocalTime;

@Entity
@Table(name = "bill")
public class Bill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;

	@Column(nullable = false, length = 50)
	private String billNo;

	@Column(nullable = false, length = 40)
	private String billType;

	@Column(nullable = false, length = 40)
	private String billCategory = "REGULAR";

	@Column(nullable = false)
	private Long patientId;
	private Long opdVisitId;
	private Long ipdAdmissionId;
	private Long pharmacySaleId;
	private Long patientCategoryId;
	private Long corporateId;
	private Long tariffPlanId;

	@Column(nullable = false)
	private LocalDate billDate = LocalDate.now();

	@Column(nullable = false)
	private LocalTime billTime = LocalTime.now();

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal grossAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal discountAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxableAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal roundOffAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal netAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal paidAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal advanceAdjusted = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal dueAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal patientPayableAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal payerPayableAmount = BigDecimal.ZERO;

	@Column(nullable = false, length = 40)
	private String billStatus = "DRAFT";

	@Column(nullable = false, length = 40)
	private String paymentStatus = "UNPAID";

	private String remarks;
	private Instant finalizedAt;
	private Long finalizedBy;
	private Instant cancelledAt;
	private Long cancelledBy;
	private String cancellationReason;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;

	public void recalculate(BigDecimal gross, BigDecimal discount, BigDecimal taxable, BigDecimal tax, BigDecimal net) {
		this.grossAmount = gross;
		this.discountAmount = discount;
		this.taxableAmount = taxable;
		this.taxAmount = tax;
		this.netAmount = net.add(roundOffAmount);
		recalculateDue();
	}

	public void markFinalized(Long userId) {
		if (!"DRAFT".equals(billStatus)) {
			throw new IllegalStateException("Only DRAFT bill can be finalized");
		}
		this.billStatus = "FINALIZED";
		this.finalizedBy = userId;
		this.finalizedAt = Instant.now();
		recalculateDue();
	}

	public void applyPayment(BigDecimal amount) {
		this.paidAmount = this.paidAmount.add(amount);
		recalculateDue();
	}

	private void recalculateDue() {
		this.dueAmount = netAmount.subtract(paidAmount).subtract(advanceAdjusted);
		if (dueAmount.compareTo(BigDecimal.ZERO) < 0) {
			this.dueAmount = BigDecimal.ZERO;
		}
		if (netAmount.compareTo(BigDecimal.ZERO) == 0 || dueAmount.compareTo(BigDecimal.ZERO) == 0) {
			this.paymentStatus = "PAID";
		}
		else if (paidAmount.add(advanceAdjusted).compareTo(BigDecimal.ZERO) > 0) {
			this.paymentStatus = "PART_PAID";
		}
		else if (payerPayableAmount.compareTo(BigDecimal.ZERO) > 0) {
			this.paymentStatus = "CREDIT";
		}
		else {
			this.paymentStatus = "UNPAID";
		}
	}

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public String getBillNo() { return billNo; }
	public String getBillType() { return billType; }
	public String getBillCategory() { return billCategory; }
	public Long getPatientId() { return patientId; }
	public Long getOpdVisitId() { return opdVisitId; }
	public Long getIpdAdmissionId() { return ipdAdmissionId; }
	public LocalDate getBillDate() { return billDate; }
	public BigDecimal getGrossAmount() { return grossAmount; }
	public BigDecimal getDiscountAmount() { return discountAmount; }
	public BigDecimal getTaxAmount() { return taxAmount; }
	public BigDecimal getNetAmount() { return netAmount; }
	public BigDecimal getPaidAmount() { return paidAmount; }
	public BigDecimal getAdvanceAdjusted() { return advanceAdjusted; }
	public BigDecimal getDueAmount() { return dueAmount; }
	public String getBillStatus() { return billStatus; }
	public String getPaymentStatus() { return paymentStatus; }

	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setBillNo(String billNo) { this.billNo = billNo; }
	public void setBillType(String billType) { this.billType = billType; }
	public void setBillCategory(String billCategory) { this.billCategory = billCategory; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setOpdVisitId(Long opdVisitId) { this.opdVisitId = opdVisitId; }
	public void setIpdAdmissionId(Long ipdAdmissionId) { this.ipdAdmissionId = ipdAdmissionId; }
	public void setPharmacySaleId(Long pharmacySaleId) { this.pharmacySaleId = pharmacySaleId; }
	public void setPatientCategoryId(Long patientCategoryId) { this.patientCategoryId = patientCategoryId; }
	public void setCorporateId(Long corporateId) { this.corporateId = corporateId; }
	public void setTariffPlanId(Long tariffPlanId) { this.tariffPlanId = tariffPlanId; }
	public void setBillDate(LocalDate billDate) { this.billDate = billDate; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
