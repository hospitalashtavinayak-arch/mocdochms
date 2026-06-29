package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "complaint", schema = "master")
public class Complaint {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String complaintCode;

	@Column(nullable = false, length = 200)
	private String complaintName;

	private Long departmentId;
	private String specialty;
	private String complaintGroup;

	@Column(nullable = false)
	private boolean severityApplicable;

	@Column(nullable = false)
	private boolean durationRequired = true;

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
	public String getComplaintCode() { return complaintCode; }
	public String getComplaintName() { return complaintName; }
	public Long getDepartmentId() { return departmentId; }
	public String getComplaintGroup() { return complaintGroup; }
	public boolean isSeverityApplicable() { return severityApplicable; }
	public boolean isDurationRequired() { return durationRequired; }
	public boolean isActive() { return active; }
	public int getSortOrder() { return sortOrder; }
}
