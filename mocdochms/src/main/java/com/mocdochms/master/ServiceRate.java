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
@Table(name = "service_rate", schema = "master")
public class ServiceRate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false)
	private Long tariffPlanId;

	@Column(nullable = false)
	private Long serviceId;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rate;

	@Column(precision = 14, scale = 2)
	private BigDecimal emergencyRate;

	@Column(precision = 14, scale = 2)
	private BigDecimal nightRate;

	@Column(nullable = false)
	private LocalDate effectiveFrom;

	private LocalDate effectiveTo;

	@Column(nullable = false)
	private boolean approvalRequired;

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

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public Long getTariffPlanId() { return tariffPlanId; }
	public Long getServiceId() { return serviceId; }
	public BigDecimal getRate() { return rate; }
	public BigDecimal getEmergencyRate() { return emergencyRate; }
	public BigDecimal getNightRate() { return nightRate; }
	public LocalDate getEffectiveFrom() { return effectiveFrom; }
	public LocalDate getEffectiveTo() { return effectiveTo; }
	public boolean isApprovalRequired() { return approvalRequired; }
	public boolean isActive() { return active; }
}
