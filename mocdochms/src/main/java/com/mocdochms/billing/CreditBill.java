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
@Table(name = "credit_bill")
public class CreditBill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;
	private Long financialYearId;

	@Column(nullable = false)
	private Long billId;

	@Column(nullable = false)
	private Long patientId;

	private Long corporateId;
	private Long payerId;

	@Column(nullable = false, length = 40)
	private String payerType;

	@Column(nullable = false)
	private LocalDate creditDate = LocalDate.now();

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal creditAmount = BigDecimal.ZERO;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal settledAmount = BigDecimal.ZERO;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal dueAmount = BigDecimal.ZERO;

	@Column(nullable = false, length = 40)
	private String creditStatus = "OPEN";

	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;
}
