package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patient_document")
public class PatientDocument {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long branchId;
	@Column(nullable = false)
	private Long patientId;
	@Column(nullable = false, length = 60)
	private String documentType;
	@Column(nullable = false, length = 200)
	private String documentName;
	@Column(nullable = false, length = 250)
	private String fileName;
	@Column(nullable = false, length = 500)
	private String filePath;
	private String fileMimeType;
	private Long fileSizeBytes;
	private String relatedModule;
	private Long relatedEntityId;
	@Column(nullable = false, length = 40)
	private String verificationStatus = "NOT_VERIFIED";
	private Instant verifiedAt;
	private Long verifiedBy;
	private String remarks;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	private Instant updatedAt;
	private Long updatedBy;
	@Column(nullable = false)
	private boolean deleted;
	@Version
	private long version;
}
