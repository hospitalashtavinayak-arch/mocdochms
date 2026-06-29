package com.mocdochms.master;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "opd_visit_complaint", schema = "opd")
public class OpdVisitComplaint {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long branchId;

	@Column(nullable = false)
	private Long opdVisitId;

	@Column(nullable = false)
	private Long patientId;

	private Long complaintId;

	@Column(nullable = false, length = 300)
	private String complaintText;

	private Integer durationValue;
	private String durationUnit;
	private String severity;
	private String remarks;
	private Instant createdAt;
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;

	@Column(nullable = false)
	private boolean deleted;

	@jakarta.persistence.Version
	private long version;
}
