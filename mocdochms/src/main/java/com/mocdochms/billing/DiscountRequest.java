package com.mocdochms.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "discount_request")
public class DiscountRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long billId;
	@Column(nullable = false, length = 40)
	private String requestedDiscountType;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal requestedValue;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal requestedAmount;
	@Column(precision = 14, scale = 2)
	private BigDecimal approvedAmount;
	@Column(nullable = false, length = 500)
	private String reason;
	private Long workflowInstanceId;
	@Column(nullable = false, length = 40)
	private String requestStatus = "REQUESTED";
	@Column(nullable = false)
	private Long requestedBy;
	private Instant requestedAt = Instant.now();
	private Long approvedBy;
	private Instant approvedAt;
	private Instant createdAt = Instant.now();
	private Instant updatedAt;

	public Long getId() { return id; }
	public void setBranchId(Long branchId) { this.branchId = branchId; }
	public void setBillId(Long billId) { this.billId = billId; }
	public void setRequestedDiscountType(String requestedDiscountType) { this.requestedDiscountType = requestedDiscountType; }
	public void setRequestedValue(BigDecimal requestedValue) { this.requestedValue = requestedValue; }
	public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }
	public void setReason(String reason) { this.reason = reason; }
	public void setWorkflowInstanceId(Long workflowInstanceId) { this.workflowInstanceId = workflowInstanceId; }
	public void setRequestedBy(Long requestedBy) { this.requestedBy = requestedBy; }
}
