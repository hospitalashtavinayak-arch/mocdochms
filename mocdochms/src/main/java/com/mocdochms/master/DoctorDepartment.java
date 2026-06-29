package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "doctor_department", schema = "master")
public class DoctorDepartment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false)
	private Long doctorId;

	@Column(nullable = false)
	private Long departmentId;

	@Column(nullable = false)
	private boolean primaryDepartment;

	@Column(nullable = false)
	private boolean opdAllowed = true;

	@Column(nullable = false)
	private boolean ipdAllowed = true;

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
}
