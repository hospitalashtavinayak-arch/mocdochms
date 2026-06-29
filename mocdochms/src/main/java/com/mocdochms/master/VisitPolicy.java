package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "visit_policy", schema = "master")
public class VisitPolicy {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false)
	private Long visitCategoryId;

	private Long patientCategoryId;

	@Column(nullable = false)
	private boolean sameDoctorRequired;

	@Column(nullable = false)
	private boolean sameDepartmentRequired;

	@Column(nullable = false)
	private boolean allowMultipleSameDay;

	@Column(nullable = false)
	private boolean autoCreateBill;

	@Column(nullable = false)
	private boolean autoGenerateToken;

	private Long registrationServiceId;
	private Long consultationServiceId;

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
	public Long getVisitCategoryId() { return visitCategoryId; }
	public Long getPatientCategoryId() { return patientCategoryId; }
	public boolean isSameDoctorRequired() { return sameDoctorRequired; }
	public boolean isSameDepartmentRequired() { return sameDepartmentRequired; }
	public boolean isAllowMultipleSameDay() { return allowMultipleSameDay; }
	public boolean isAutoCreateBill() { return autoCreateBill; }
	public boolean isAutoGenerateToken() { return autoGenerateToken; }
	public Long getRegistrationServiceId() { return registrationServiceId; }
	public Long getConsultationServiceId() { return consultationServiceId; }
	public boolean isActive() { return active; }
}
