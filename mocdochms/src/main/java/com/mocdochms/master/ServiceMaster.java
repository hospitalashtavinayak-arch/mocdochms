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
@Table(name = "service_master", schema = "master")
public class ServiceMaster {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String serviceCode;

	@Column(nullable = false, length = 200)
	private String serviceName;

	@Column(nullable = false)
	private Long serviceGroupId;

	@Column(nullable = false, length = 40)
	private String serviceType;

	private Long departmentId;

	@Column(nullable = false)
	private boolean doctorRequired;

	@Column(nullable = false)
	private boolean taxable;

	private String taxCategory;

	@Column(precision = 5, scale = 2)
	private BigDecimal gstRate = BigDecimal.ZERO;

	@Column(nullable = false)
	private boolean billable = true;

	@Column(nullable = false)
	private boolean autoPostAccount;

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
	public String getServiceCode() { return serviceCode; }
	public String getServiceName() { return serviceName; }
	public Long getServiceGroupId() { return serviceGroupId; }
	public String getServiceType() { return serviceType; }
	public Long getDepartmentId() { return departmentId; }
	public boolean isDoctorRequired() { return doctorRequired; }
	public boolean isTaxable() { return taxable; }
	public BigDecimal getGstRate() { return gstRate; }
	public boolean isBillable() { return billable; }
	public boolean isActive() { return active; }
}
