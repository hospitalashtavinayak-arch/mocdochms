package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "referral_source", schema = "master")
public class ReferralSource {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String referralCode;

	@Column(nullable = false, length = 200)
	private String referralName;

	@Column(nullable = false, length = 40)
	private String referralType;

	private String contactPerson;
	private String mobile;
	private String email;
	private String address;
	private String city;

	@Column(nullable = false)
	private boolean commissionApplicable;

	@Column(nullable = false)
	private boolean tdsApplicable;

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
	public String getReferralCode() { return referralCode; }
	public String getReferralName() { return referralName; }
	public String getReferralType() { return referralType; }
	public String getMobile() { return mobile; }
	public boolean isCommissionApplicable() { return commissionApplicable; }
	public boolean isTdsApplicable() { return tdsApplicable; }
	public boolean isActive() { return active; }
}
