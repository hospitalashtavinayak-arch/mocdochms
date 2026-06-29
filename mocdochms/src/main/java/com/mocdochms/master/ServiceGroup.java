package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "service_group", schema = "master")
public class ServiceGroup {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false, length = 40)
	private String groupCode;

	@Column(nullable = false, length = 150)
	private String groupName;

	@Column(nullable = false, length = 40)
	private String groupType;

	private Long parentGroupId;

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
	public String getGroupCode() { return groupCode; }
	public String getGroupName() { return groupName; }
	public String getGroupType() { return groupType; }
	public boolean isActive() { return active; }
}
