package com.mocdochms.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "bill_cancellation_request")
public class BillCancellationRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long billId;
	@Column(nullable = false, length = 500)
	private String cancellationReason;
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
	public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
	public void setWorkflowInstanceId(Long workflowInstanceId) { this.workflowInstanceId = workflowInstanceId; }
	public void setRequestedBy(Long requestedBy) { this.requestedBy = requestedBy; }
}
