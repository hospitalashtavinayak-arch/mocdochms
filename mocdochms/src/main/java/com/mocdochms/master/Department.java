package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "department", schema = "master")
public class Department {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 30)
	private String departmentCode;

	@Column(nullable = false, length = 150)
	private String departmentName;

	@Column(nullable = false, length = 40)
	private String departmentType = "CLINICAL";

	private Long parentDepartmentId;

	@Column(nullable = false)
	private boolean opdEnabled;
	@Column(nullable = false)
	private boolean ipdEnabled;
	@Column(nullable = false)
	private boolean labEnabled;
	@Column(nullable = false)
	private boolean radiologyEnabled;
	@Column(nullable = false)
	private boolean pharmacyEnabled;
	@Column(nullable = false)
	private boolean billingEnabled;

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
	public String getDepartmentCode() { return departmentCode; }
	public String getDepartmentName() { return departmentName; }
	public String getDepartmentType() { return departmentType; }
	public boolean isOpdEnabled() { return opdEnabled; }
	public boolean isIpdEnabled() { return ipdEnabled; }
	public boolean isActive() { return active; }
	public int getSortOrder() { return sortOrder; }
}
