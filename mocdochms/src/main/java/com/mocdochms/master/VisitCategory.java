package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "visit_category", schema = "master")
public class VisitCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String categoryCode;

	@Column(nullable = false, length = 150)
	private String categoryName;

	private Integer validityDays;

	@Column(nullable = false)
	private boolean chargeRequired;

	@Column(nullable = false)
	private boolean registrationFeeRequired;

	@Column(nullable = false)
	private boolean consultationFeeRequired;

	@Column(nullable = false)
	private boolean requiresOldVisit;

	@Column(nullable = false)
	private boolean requiresDoctor = true;

	@Column(nullable = false)
	private boolean emergencyFlag;

	@Column(nullable = false)
	private int queuePriority = 1;

	@Column(nullable = false)
	private boolean active = true;

	@Column(nullable = false)
	private int sortOrder = 1;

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
	public String getCategoryCode() { return categoryCode; }
	public String getCategoryName() { return categoryName; }
	public Integer getValidityDays() { return validityDays; }
	public boolean isChargeRequired() { return chargeRequired; }
	public boolean isRegistrationFeeRequired() { return registrationFeeRequired; }
	public boolean isConsultationFeeRequired() { return consultationFeeRequired; }
	public boolean isRequiresOldVisit() { return requiresOldVisit; }
	public boolean isRequiresDoctor() { return requiresDoctor; }
	public boolean isEmergencyFlag() { return emergencyFlag; }
	public int getQueuePriority() { return queuePriority; }
	public boolean isActive() { return active; }
}
