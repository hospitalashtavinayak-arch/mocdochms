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
@Table(name = "accounting_posting")
public class AccountingPosting {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 60)
	private String sourceEvent;

	@Column(nullable = false, length = 100)
	private String sourceTable;

	@Column(nullable = false)
	private Long sourceId;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal amount;

	@Column(nullable = false, length = 40)
	private String postingStatus = "PENDING";

	private Long voucherId;
	private String errorMessage;
	private Instant postedAt;
	private Instant createdAt = Instant.now();
	private Long createdBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;
}
