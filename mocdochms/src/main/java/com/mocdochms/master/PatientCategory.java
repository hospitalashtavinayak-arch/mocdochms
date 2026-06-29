package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "patient_category", schema = "master")
public class PatientCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String categoryCode;

	@Column(nullable = false, length = 150)
	private String categoryName;

	@Column(nullable = false, length = 40)
	private String payerType;

	@Column(nullable = false)
	private boolean creditAllowed;

	@Column(nullable = false)
	private boolean approvalRequired;

	@Column(nullable = false)
	private boolean documentRequired;

	@Column(nullable = false, length = 30)
	private String defaultBillingMode = "CASH";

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
	public String getPayerType() { return payerType; }
	public boolean isCreditAllowed() { return creditAllowed; }
	public boolean isApprovalRequired() { return approvalRequired; }
	public boolean isDocumentRequired() { return documentRequired; }
	public String getDefaultBillingMode() { return defaultBillingMode; }
	public boolean isActive() { return active; }
}
