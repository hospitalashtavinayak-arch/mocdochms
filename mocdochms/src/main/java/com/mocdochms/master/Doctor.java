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
@Table(name = "doctor_profile", schema = "master")
public class Doctor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String doctorCode;

	@Column(nullable = false, length = 200)
	private String displayName;

	@Column(nullable = false, length = 100)
	private String firstName;

	private String middleName;
	private String lastName;
	private String gender;
	private String mobile;
	private String email;
	private String qualification;
	private String specialization;
	private String registrationNo;
	private Long primaryDepartmentId;
	private Long unitId;

	@Column(nullable = false)
	private boolean opdAllowed = true;
	@Column(nullable = false)
	private boolean ipdAllowed = true;
	@Column(nullable = false)
	private boolean emergencyAllowed;
	@Column(nullable = false)
	private boolean surgeryAllowed;

	private Long consultationServiceId;

	@Column(nullable = false)
	private boolean shareApplicable;
	private String shareType;
	@Column(precision = 14, scale = 2)
	private BigDecimal shareValue;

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
	public String getDoctorCode() { return doctorCode; }
	public String getDisplayName() { return displayName; }
	public String getMobile() { return mobile; }
	public String getQualification() { return qualification; }
	public String getSpecialization() { return specialization; }
	public Long getPrimaryDepartmentId() { return primaryDepartmentId; }
	public Long getUnitId() { return unitId; }
	public boolean isOpdAllowed() { return opdAllowed; }
	public boolean isIpdAllowed() { return ipdAllowed; }
	public boolean isActive() { return active; }
}
