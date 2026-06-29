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
@Table(name = "payment_allocation")
public class PaymentAllocation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long receiptId;
	@Column(nullable = false)
	private Long billId;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal allocatedAmount;
	@Column(nullable = false, length = 40)
	private String allocationStatus = "ACTIVE";
	private Instant createdAt = Instant.now();
	private Long createdBy;

	public void setReceiptId(Long receiptId) { this.receiptId = receiptId; }
	public void setBillId(Long billId) { this.billId = billId; }
	public void setAllocatedAmount(BigDecimal allocatedAmount) { this.allocatedAmount = allocatedAmount; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
