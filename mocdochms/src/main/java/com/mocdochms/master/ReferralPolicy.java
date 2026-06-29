package com.mocdochms.master;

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
@Table(name = "referral_policy", schema = "master")
public class ReferralPolicy {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false)
	private Long referralSourceId;

	private Long serviceGroupId;
	private Long serviceId;

	@Column(nullable = false, length = 30)
	private String policyType;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal policyValue;

	@Column(precision = 14, scale = 2)
	private BigDecimal maxAmount;

	@Column(precision = 5, scale = 2)
	private BigDecimal tdsPercent = BigDecimal.ZERO;

	@Column(nullable = false)
	private LocalDate validFrom;

	private LocalDate validTo;

	@Column(nullable = false)
	private boolean active = true;

	private Instant createdAt;
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;
}
