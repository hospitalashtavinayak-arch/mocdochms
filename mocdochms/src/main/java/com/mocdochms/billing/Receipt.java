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
@Table(name = "receipt")
public class Receipt {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String receiptNo;
	@Column(nullable = false)
	private Long patientId;
	private Long corporateId;
	@Column(nullable = false)
	private LocalDate receiptDate = LocalDate.now();
	@Column(nullable = false)
	private LocalTime receiptTime = LocalTime.now();
	@Column(nullable = false, length = 40)
	private String receiptType = "BILL_PAYMENT";
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal amount;
	@Column(nullable = false, length = 40)
	private String paymentMode;
	private String paymentReferenceNo;
	private String bankName;
	private String cardLast4;
	private String upiId;
	@Column(nullable = false, length = 40)
	private String receiptStatus = "ACTIVE";
	private String remarks;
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

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public String getReceiptNo() { return receiptNo; }
	public Long getPatientId() { return patientId; }
	public LocalDate getReceiptDate() { return receiptDate; }
	public String getReceiptType() { return receiptType; }
	public BigDecimal getAmount() { return amount; }
	public String getPaymentMode() { return paymentMode; }
	public String getReceiptStatus() { return receiptStatus; }

	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setCorporateId(Long corporateId) { this.corporateId = corporateId; }
	public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }
	public void setReceiptType(String receiptType) { this.receiptType = receiptType; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }
	public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
	public void setPaymentReferenceNo(String paymentReferenceNo) { this.paymentReferenceNo = paymentReferenceNo; }
	public void setBankName(String bankName) { this.bankName = bankName; }
	public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
	public void setUpiId(String upiId) { this.upiId = upiId; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
