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
@Table(name = "payer_split")
public class PayerSplit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long billId;
	@Column(nullable = false, length = 40)
	private String payerType;
	private Long payerId;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal payableAmount;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal paidAmount = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal dueAmount = BigDecimal.ZERO;
	@Column(nullable = false, length = 40)
	private String splitStatus = "ACTIVE";
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
}
