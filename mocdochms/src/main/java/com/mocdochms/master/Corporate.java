package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "corporate", schema = "master")
public class Corporate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String corporateCode;

	@Column(nullable = false, length = 200)
	private String corporateName;

	@Column(nullable = false, length = 50)
	private String corporateType;

	private String contactPerson;
	private String mobile;
	private String email;
	private String gstin;
	private String panNo;
	private String addressLine1;
	private String addressLine2;
	private String city;
	private String district;
	private String state;
	private String pincode;

	@Column(nullable = false)
	private boolean creditAllowed = true;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal creditLimit = BigDecimal.ZERO;

	@Column(nullable = false)
	private int creditDays;

	@Column(nullable = false)
	private boolean approvalRequired = true;

	@Column(nullable = false)
	private boolean documentRequired = true;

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
	public String getCorporateCode() { return corporateCode; }
	public String getCorporateName() { return corporateName; }
	public String getCorporateType() { return corporateType; }
	public String getMobile() { return mobile; }
	public String getGstin() { return gstin; }
	public boolean isCreditAllowed() { return creditAllowed; }
	public BigDecimal getCreditLimit() { return creditLimit; }
	public int getCreditDays() { return creditDays; }
	public boolean isActive() { return active; }
	public boolean isDeleted() { return deleted; }
}
