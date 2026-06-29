package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "tariff_plan", schema = "master")
public class TariffPlan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String tariffCode;

	@Column(nullable = false, length = 150)
	private String tariffName;

	@Column(nullable = false, length = 40)
	private String payerType;

	private Long patientCategoryId;
	private Long corporateId;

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

	public Long getId() { return id; }
	public Long getBranchId() { return branchId; }
	public String getTariffCode() { return tariffCode; }
	public String getTariffName() { return tariffName; }
	public String getPayerType() { return payerType; }
	public Long getPatientCategoryId() { return patientCategoryId; }
	public Long getCorporateId() { return corporateId; }
	public LocalDate getValidFrom() { return validFrom; }
	public LocalDate getValidTo() { return validTo; }
	public boolean isActive() { return active; }
}
