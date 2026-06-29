package com.mocdochms.patient;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patient_merge_audit")
public class PatientMergeAudit {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Long mergeRequestId;
	@Column(nullable = false)
	private Long sourcePatientId;
	@Column(nullable = false)
	private Long targetPatientId;
	@Column(nullable = false, length = 100)
	private String entityName;
	@Column(nullable = false)
	private Long entityId;
	@Column(nullable = false, length = 40)
	private String actionTaken;
	@Lob
	private String oldValue;
	@Lob
	private String newValue;
	private Instant createdAt = Instant.now();
	private Long createdBy;
	public void setMergeRequestId(Long mergeRequestId) { this.mergeRequestId = mergeRequestId; }
	public void setSourcePatientId(Long sourcePatientId) { this.sourcePatientId = sourcePatientId; }
	public void setTargetPatientId(Long targetPatientId) { this.targetPatientId = targetPatientId; }
	public void setEntityName(String entityName) { this.entityName = entityName; }
	public void setEntityId(Long entityId) { this.entityId = entityId; }
	public void setActionTaken(String actionTaken) { this.actionTaken = actionTaken; }
	public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
