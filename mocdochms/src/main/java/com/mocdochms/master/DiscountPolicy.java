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
@Table(name = "discount_policy", schema = "master")
public class DiscountPolicy {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String policyCode;

	@Column(nullable = false, length = 150)
	private String policyName;

	private Long patientCategoryId;
	private Long serviceGroupId;
	private Long serviceId;

	@Column(nullable = false, length = 30)
	private String discountType;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal discountValue;

	@Column(precision = 14, scale = 2)
	private BigDecimal maxDiscountAmount;

	@Column(nullable = false)
	private boolean approvalRequired;

	private String workflowCode;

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
	public String getPolicyCode() { return policyCode; }
	public String getPolicyName() { return policyName; }
	public Long getPatientCategoryId() { return patientCategoryId; }
	public Long getServiceGroupId() { return serviceGroupId; }
	public Long getServiceId() { return serviceId; }
	public String getDiscountType() { return discountType; }
	public BigDecimal getDiscountValue() { return discountValue; }
	public BigDecimal getMaxDiscountAmount() { return maxDiscountAmount; }
	public boolean isApprovalRequired() { return approvalRequired; }
	public String getWorkflowCode() { return workflowCode; }
	public LocalDate getValidFrom() { return validFrom; }
	public LocalDate getValidTo() { return validTo; }
	public boolean isActive() { return active; }
}
