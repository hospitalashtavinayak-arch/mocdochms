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
@Table(name = "refund")
public class Refund {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;
	@Column(nullable = false, length = 50)
	private String refundNo;
	@Column(nullable = false)
	private Long patientId;
	private Long billId;
	private Long receiptId;
	private Long patientAdvanceId;
	@Column(nullable = false)
	private LocalDate refundDate = LocalDate.now();
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal refundAmount;
	@Column(nullable = false, length = 40)
	private String refundMode;
	@Column(nullable = false, length = 500)
	private String reason;
	private Long workflowInstanceId;
	@Column(nullable = false, length = 40)
	private String refundStatus = "REQUESTED";
	@Column(nullable = false)
	private Long requestedBy;
	private Instant requestedAt = Instant.now();
	private Long approvedBy;
	private Instant approvedAt;
	private Long paidBy;
	private Instant paidAt;
	private Instant createdAt = Instant.now();
	private Instant updatedAt;

	public Long getId() { return id; }
	public String getRefundNo() { return refundNo; }
	public BigDecimal getRefundAmount() { return refundAmount; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setFinancialYearId(Long financialYearId) { this.financialYearId = financialYearId; }
	public void setRefundNo(String refundNo) { this.refundNo = refundNo; }
	public void setPatientId(Long patientId) { this.patientId = patientId; }
	public void setBillId(Long billId) { this.billId = billId; }
	public void setReceiptId(Long receiptId) { this.receiptId = receiptId; }
	public void setPatientAdvanceId(Long patientAdvanceId) { this.patientAdvanceId = patientAdvanceId; }
	public void setRefundDate(LocalDate refundDate) { this.refundDate = refundDate; }
	public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
	public void setRefundMode(String refundMode) { this.refundMode = refundMode; }
	public void setReason(String reason) { this.reason = reason; }
	public void setWorkflowInstanceId(Long workflowInstanceId) { this.workflowInstanceId = workflowInstanceId; }
	public void setRequestedBy(Long requestedBy) { this.requestedBy = requestedBy; }
}
