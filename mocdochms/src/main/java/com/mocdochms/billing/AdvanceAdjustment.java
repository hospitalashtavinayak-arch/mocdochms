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
@Table(name = "advance_adjustment")
public class AdvanceAdjustment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long patientAdvanceId;
	@Column(nullable = false)
	private Long billId;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal adjustedAmount;
	@Column(nullable = false, length = 40)
	private String adjustmentStatus = "ACTIVE";
	private Instant createdAt = Instant.now();
	private Long createdBy;
}
